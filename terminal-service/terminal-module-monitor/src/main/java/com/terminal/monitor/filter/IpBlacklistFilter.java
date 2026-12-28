package com.terminal.monitor.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.Result;
import com.terminal.monitor.service.MonitorIpBlacklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 在接口处理前拒绝已封禁 IP 的请求。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
@RequiredArgsConstructor
public class IpBlacklistFilter extends OncePerRequestFilter {

    // 全站 IP 封禁服务
    private final MonitorIpBlacklistService ipBlacklistService;

    // 标准失败响应序列化
    private final ObjectMapper objectMapper;

    /**
     * 跳过预检请求，直接向已封禁 IP 返回 403。
     *
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @param filterChain 后续过滤器链
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (HttpMethod.OPTIONS.matches(request.getMethod())
                || !ipBlacklistService.isIpBanned(IpUtil.getIpAddressOrUnknown(request))) {
            filterChain.doFilter(request, response);
            return;
        }

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getOutputStream(), Result.error(ResultCodeEnum.IP_BLOCKED));
    }
}
