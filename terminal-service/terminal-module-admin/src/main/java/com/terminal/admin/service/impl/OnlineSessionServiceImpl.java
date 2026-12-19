package com.terminal.admin.service.impl;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.terminal.admin.model.vo.session.FindOnlineSessionPageListReqVO;
import com.terminal.admin.model.vo.session.FindOnlineSessionRspVO;
import com.terminal.admin.model.vo.session.FindOnlineSessionSummaryRspVO;
import com.terminal.admin.service.OnlineSessionService;
import com.terminal.auth.service.TokenService;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.entity.SysUserRoleDO;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.domain.mapper.SysUserRoleMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.auth.SessionClientTypeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 以 Redis 中的有效登录映射为准管理在线设备。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnlineSessionServiceImpl implements OnlineSessionService {

    private static final Comparator<OnlineSession> LOGIN_ORDER =
            Comparator.comparing((OnlineSession session) -> session.loginTime,
                            Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(session -> session.token);

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;

    /**
     * 将 Redis 在线会话与批量查出的用户信息合并，再按登录时间筛选和分页。
     */
    @Override
    public PageResult<FindOnlineSessionRspVO> findOnlineSessionPageList(FindOnlineSessionPageListReqVO request) {
        String currentToken = StpUtil.getTokenValue();
        SessionClientTypeEnum clientType = SessionClientTypeEnum.fromCode(request.getClientType());
        String loginIp = normalizeKeyword(request.getLoginIp());
        String keyword = normalizeKeyword(request.getKeyword());
        List<OnlineSession> sessions = findOnlineSessions()
                .filter(session -> clientType == null || session.clientType == clientType)
                .filter(session -> loginIp.isEmpty() || containsKeyword(session.loginIp, loginIp))
                .collect(Collectors.toList());
        List<String> userUuids = sessions.stream().map(session -> session.userUuid).distinct()
                .collect(Collectors.toList());

        Map<String, SysUserDO> users = findUsers(userUuids);
        List<OnlineSession> matches = sessions.stream()
                .filter(session -> matchesUser(users.get(session.userUuid), keyword))
                .sorted(LOGIN_ORDER)
                .collect(Collectors.toList());

        long size = request.getSize();
        long lastPage = Math.max(1, (matches.size() + size - 1) / size);
        long current = Math.min(request.getCurrent(), lastPage);
        int from = (int) ((current - 1) * size);
        int to = (int) Math.min(from + size, matches.size());
        List<OnlineSession> page = matches.subList(from, to);
        List<String> pageUserUuids = page.stream().map(session -> session.userUuid).distinct()
                .collect(Collectors.toList());
        Map<String, List<String>> roles = findRoles(pageUserUuids);

        List<FindOnlineSessionRspVO> data = page.stream()
                .map(session -> toAdminResponse(session, currentToken, users.get(session.userUuid),
                        roles.getOrDefault(session.userUuid, Collections.emptyList())))
                .collect(Collectors.toList());
        return PageResult.success(matches.size(), current, size, data);
    }

    /**
     * 汇总有效会话，保留历史设备在总数中的计数。
     */
    @Override
    public FindOnlineSessionSummaryRspVO findOnlineSessionSummary() {
        List<OnlineSession> sessions = findOnlineSessions().collect(Collectors.toList());
        return FindOnlineSessionSummaryRspVO.builder()
                .onlineSessionCount(sessions.size())
                .onlineUserCount(sessions.stream().map(session -> session.userUuid).distinct().count())
                .webCount(sessions.stream().filter(session -> session.clientType == SessionClientTypeEnum.WEB).count())
                .adminCount(sessions.stream().filter(session -> session.clientType == SessionClientTypeEnum.ADMIN)
                        .count())
                .mpCount(sessions.stream().filter(session -> session.clientType == SessionClientTypeEnum.MP).count())
                .build();
    }

    /**
     * 按认证账号查询设备，并优先展示当前设备。
     */
    @Override
    public List<FindOnlineSessionRspVO> findMySessionList() {
        String userUuid = StpUtil.getLoginIdAsString();
        String currentToken = StpUtil.getTokenValue();
        return StpUtil.getTokenValueListByLoginId(userUuid).stream()
                .distinct()
                .map(this::readOnlineSession)
                .filter(session -> session != null && userUuid.equals(session.userUuid))
                .sorted(Comparator.comparing((OnlineSession session) -> !session.token.equals(currentToken))
                        .thenComparing(LOGIN_ORDER))
                .map(session -> toResponse(session, currentToken).build())
                .collect(Collectors.toList());
    }

    /**
     * 核对管理员指定的目标账号和会话后下线该设备。
     */
    @Override
    public void kickoutSession(String userUuid, String sessionKey) {
        kickoutOne(userUuid, sessionKey);
    }

    /**
     * 下线目标账号的有效会话，保护发起请求的设备。
     */
    @Override
    public int kickoutUserSessions(String userUuid) {
        return kickoutAllExceptCurrent(userUuid);
    }

    /**
     * 将个人设备下线操作限定在当前认证账号内。
     */
    @Override
    public void kickoutMySession(String sessionKey) {
        kickoutOne(StpUtil.getLoginIdAsString(), sessionKey);
    }

    /**
     * 在当前认证账号范围内下线其他设备。
     */
    @Override
    public int kickoutMyOtherSessions() {
        return kickoutAllExceptCurrent(StpUtil.getLoginIdAsString());
    }

    /**
     * 从 Redis 的 Token 映射键提取凭证，并过滤已失效的会话。
     */
    private Stream<OnlineSession> findOnlineSessions() {
        String prefix = StpUtil.getStpLogic().splicingKeyTokenValue("");
        return StpUtil.searchTokenValue("", 0, -1, false).stream()
                .map(value -> value.startsWith(prefix) ? value.substring(prefix.length()) : value)
                .distinct()
                .map(this::readOnlineSession)
                .filter(Objects::nonNull);
    }

    /**
     * 校验登录映射和有效期，读取已有设备信息，兼容此前签发的 Token。
     */
    private OnlineSession readOnlineSession(String token) {
        Object loginId = StpUtil.getLoginIdByToken(token);
        if (loginId == null) {
            return null;
        }
        long timeout = StpUtil.getTokenTimeout(token);
        StpLogic logic = StpUtil.getStpLogic();
        if (timeout <= SaTokenDao.NOT_VALUE_EXPIRE
                || logic.getTokenActiveTimeoutByToken(token) <= SaTokenDao.NOT_VALUE_EXPIRE) {
            return null;
        }

        SaSession metadata = logic.getTokenSessionByToken(token, false);
        Map<String, Object> values = metadata == null ? Collections.emptyMap() : metadata.getDataMap();
        String clientCode = (String) values.get(TokenService.CLIENT_TYPE);
        SessionClientTypeEnum clientType = SessionClientTypeEnum.fromCode(clientCode);
        return new OnlineSession(token, loginId.toString(), clientType,
                (String) values.get(TokenService.LOGIN_IP), (String) values.get(TokenService.BROWSER),
                (String) values.get(TokenService.OS), (String) values.get(TokenService.LOGIN_TIME), timeout);
    }

    /**
     * 一次查询当前范围内展示所需的有效用户资料。
     */
    private Map<String, SysUserDO> findUsers(List<String> userUuids) {
        if (userUuids.isEmpty()) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<SysUserDO> query = new LambdaQueryWrapper<SysUserDO>()
                .select(SysUserDO::getUuid, SysUserDO::getUserName, SysUserDO::getNickName,
                        SysUserDO::getAvatar, SysUserDO::getEmail)
                .eq(SysUserDO::getIsDeleted, 0)
                .in(SysUserDO::getUuid, userUuids);
        return sysUserMapper.selectList(query).stream().collect(Collectors.toMap(SysUserDO::getUuid, user -> user));
    }

    /**
     * 一次查询当前页上所有去重用户的角色。
     */
    private Map<String, List<String>> findRoles(List<String> userUuids) {
        if (userUuids.isEmpty()) {
            return Collections.emptyMap();
        }
        return sysUserRoleMapper.selectByUserUuids(userUuids).stream()
                .collect(Collectors.groupingBy(SysUserRoleDO::getUserUuid,
                        Collectors.mapping(SysUserRoleDO::getRoleKey, Collectors.toList())));
    }

    /**
     * 用户关键词可匹配用户名、昵称或邮箱中的任意一项。
     */
    private boolean matchesUser(SysUserDO user, String keyword) {
        return keyword.isEmpty() || (user != null && (containsKeyword(user.getUserName(), keyword)
                || containsKeyword(user.getNickName(), keyword) || containsKeyword(user.getEmail(), keyword)));
    }

    /**
     * 统一处理关键字首尾空格和大小写。
     */
    private String normalizeKeyword(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 匹配账号字段和 IP 中出现的搜索文本。
     */
    private boolean containsKeyword(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    /**
     * 将分页结果中的设备和账号信息组装为后台列表行。
     */
    private FindOnlineSessionRspVO toAdminResponse(OnlineSession session, String currentToken, SysUserDO user,
            List<String> roles) {
        FindOnlineSessionRspVO.FindOnlineSessionRspVOBuilder builder = toResponse(session, currentToken)
                .userUuid(session.userUuid)
                .roles(roles);
        if (user != null) {
            builder.username(user.getUserName())
                    .nickname(user.getNickName())
                    .email(user.getEmail())
                    .avatar(user.getAvatar());
        }
        return builder.build();
    }

    /**
     * 将设备信息转换为接口字段并生成安全的会话句柄。
     */
    private FindOnlineSessionRspVO.FindOnlineSessionRspVOBuilder toResponse(OnlineSession session,
            String currentToken) {
        String token = session.token;
        String tokenMask = token.length() >= 12
                ? token.substring(0, 6) + "****" + token.substring(token.length() - 4) : "****";
        return FindOnlineSessionRspVO.builder()
                .sessionKey(DigestUtil.sha256Hex(token))
                .tokenMask(tokenMask)
                .clientType(session.clientType == null ? null : session.clientType.name())
                .clientTypeName(session.clientType == null ? "未知设备" : session.clientType.getDisplayName())
                .loginIp(session.loginIp)
                .os(session.os)
                .browser(session.browser)
                .loginTime(session.loginTime)
                .timeoutSeconds(session.timeoutSeconds)
                .current(token.equals(currentToken));
    }

    /**
     * 在目标账号的会话中校验摘要，并拒绝下线当前操作设备。
     */
    private void kickoutOne(String userUuid, String sessionKey) {
        String currentToken = StpUtil.getTokenValue();
        for (String token : StpUtil.getTokenValueListByLoginId(userUuid)) {
            if (!DigestUtil.sha256Hex(token).equals(sessionKey)) {
                continue;
            }
            if (token.equals(currentToken)) {
                throw new BizException(ResultCodeEnum.CURRENT_SESSION_KICKOUT_NOT_ALLOWED);
            }
            if (kickoutIfOnline(userUuid, token)) {
                log.info("下线登录会话 operatorUuid={}, targetUuid={}, count=1", StpUtil.getLoginIdAsString(), userUuid);
                return;
            }
            break;
        }
        throw new BizException(ResultCodeEnum.ONLINE_SESSION_NOT_FOUND);
    }

    /**
     * 下线目标账号的有效设备，并从结果数量中排除当前和已失效的设备。
     */
    private int kickoutAllExceptCurrent(String userUuid) {
        String currentToken = StpUtil.getTokenValue();
        int count = 0;
        List<String> tokens = StpUtil.getTokenValueListByLoginId(userUuid).stream().distinct()
                .collect(Collectors.toList());
        for (String token : tokens) {
            if (!token.equals(currentToken) && kickoutIfOnline(userUuid, token)) {
                count++;
            }
        }
        log.info("批量下线登录会话 operatorUuid={}, targetUuid={}, count={}", StpUtil.getLoginIdAsString(), userUuid, count);
        return count;
    }

    /**
     * 在下线前重新确认 Token 的归属和有效期，成功后清理对应的设备元数据。
     */
    private boolean kickoutIfOnline(String userUuid, String token) {
        StpLogic logic = StpUtil.getStpLogic();
        if (!userUuid.equals(StpUtil.getLoginIdByToken(token))
                || StpUtil.getTokenTimeout(token) <= SaTokenDao.NOT_VALUE_EXPIRE
                || logic.getTokenActiveTimeoutByToken(token) <= SaTokenDao.NOT_VALUE_EXPIRE) {
            return false;
        }
        StpUtil.kickoutByTokenValue(token);
        if (!NotLoginException.KICK_OUT.equals(logic.getLoginIdNotHandle(token))) {
            return false;
        }
        logic.deleteTokenSession(token);
        return true;
    }

    /**
     * 内部会话记录仅在服务内保留原始凭证。
     */
    @AllArgsConstructor
    private static class OnlineSession {

        private final String token;
        private final String userUuid;
        private final SessionClientTypeEnum clientType;
        private final String loginIp;
        private final String browser;
        private final String os;
        private final String loginTime;
        private final long timeoutSeconds;
    }
}
