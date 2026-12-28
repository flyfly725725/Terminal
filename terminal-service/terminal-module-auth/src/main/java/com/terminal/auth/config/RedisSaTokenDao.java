package com.terminal.auth.config;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.auto.SaTokenDaoBySessionFollowObject;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.session.SaTerminalInfo;
import cn.dev33.satoken.util.SaFoxUtil;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 的 Sa-Token 持久层实现，替代默认的内存存储，避免服务重启后 Token 与会话失效。
 */
@Slf4j
@Component
public class RedisSaTokenDao implements SaTokenDaoBySessionFollowObject {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final long SCAN_BATCH_COUNT = 1000L;

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisTemplate<String, Object> objectRedisTemplate;

    @Autowired
    public RedisSaTokenDao(RedisConnectionFactory connectionFactory) {
        this(createStringRedisTemplate(connectionFactory), createObjectRedisTemplate(connectionFactory));
        log.info("Sa-Token Redis 持久层初始化完成，Token 与会话数据将存储至 Redis");
    }

    RedisSaTokenDao(StringRedisTemplate stringRedisTemplate, RedisTemplate<String, Object> objectRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectRedisTemplate = objectRedisTemplate;
    }

    /**
     * 按键读取 Redis 中的字符串值，通常用于查询 Token 映射的登录 ID 或辅助状态。
     *
     * @param key Redis 键
     * @return 对应的字符串值，不存在时返回 null
     */
    @Override
    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 将字符串值写入 Redis 并按指定秒数设置过期时间。
     *
     * @param key Redis 键
     * @param value 字符串值
     * @param timeout 存活时间（秒），-1 表示永不过期
     */
    @Override
    public void set(String key, String value, long timeout) {
        if (timeout == 0 || timeout <= SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            stringRedisTemplate.opsForValue().set(key, value);
        } else {
            stringRedisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
        }
    }

    /**
     * 在保持原剩余过期时间不变的前提下更新指定键的字符串值。
     *
     * @param key Redis 键
     * @param value 新的字符串值
     */
    @Override
    public void update(String key, String value) {
        long expire = getTimeout(key);
        if (expire == SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        set(key, value, expire);
    }

    /**
     * 删除指定键的字符串记录。
     *
     * @param key Redis 键
     */
    @Override
    public void delete(String key) {
        stringRedisTemplate.delete(key);
    }

    /**
     * 获取指定字符串键的剩余存活时间（秒）。
     *
     * @param key Redis 键
     * @return 剩余存活秒数，-1 表示永不过期，-2 表示键不存在
     */
    @Override
    public long getTimeout(String key) {
        Long expire = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
        return expire == null ? SaTokenDao.NOT_VALUE_EXPIRE : expire;
    }

    /**
     * 修改指定字符串键的剩余存活时间。
     *
     * @param key Redis 键
     * @param timeout 新的存活时间（秒），-1 表示转为永不过期
     */
    @Override
    public void updateTimeout(String key, long timeout) {
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            if (getTimeout(key) != SaTokenDao.NEVER_EXPIRE) {
                stringRedisTemplate.persist(key);
            }
            return;
        }
        stringRedisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 按键读取 Redis 中序列化存储的对象（如 SaSession）。
     *
     * @param key Redis 键
     * @return 反序列化后的对象，不存在时返回 null
     */
    @Override
    public Object getObject(String key) {
        return objectRedisTemplate.opsForValue().get(key);
    }

    /**
     * 从现有对象存储读取指定类型，保持账号和令牌会话的 Redis 键与过期行为。
     *
     * @param key Redis 键
     * @param type 所需的对象类型
     * @param <T> 对象类型
     * @return 对应对象，键不存在时返回空值
     */
    @Override
    public <T> T getObject(String key, Class<T> type) {
        return type.cast(getObject(key));
    }

    /**
     * 将对象序列化写入 Redis 并按指定秒数设置过期时间。
     *
     * @param key Redis 键
     * @param object 待写入对象
     * @param timeout 存活时间（秒），-1 表示永不过期
     */
    @Override
    public void setObject(String key, Object object, long timeout) {
        if (timeout == 0 || timeout <= SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            objectRedisTemplate.opsForValue().set(key, object);
        } else {
            objectRedisTemplate.opsForValue().set(key, object, timeout, TimeUnit.SECONDS);
        }
    }

    /**
     * 在保持原剩余过期时间不变的前提下更新指定键的对象数据。
     *
     * @param key Redis 键
     * @param object 新的对象值
     */
    @Override
    public void updateObject(String key, Object object) {
        long expire = getObjectTimeout(key);
        if (expire == SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        setObject(key, object, expire);
    }

    /**
     * 删除指定键的对象记录。
     *
     * @param key Redis 键
     */
    @Override
    public void deleteObject(String key) {
        objectRedisTemplate.delete(key);
    }

    /**
     * 获取指定对象键的剩余存活时间（秒）。
     *
     * @param key Redis 键
     * @return 剩余存活秒数，-1 表示永不过期，-2 表示键不存在
     */
    @Override
    public long getObjectTimeout(String key) {
        Long expire = objectRedisTemplate.getExpire(key, TimeUnit.SECONDS);
        return expire == null ? SaTokenDao.NOT_VALUE_EXPIRE : expire;
    }

    /**
     * 修改指定对象键的剩余存活时间。
     *
     * @param key Redis 键
     * @param timeout 新的存活时间（秒），-1 表示转为永不过期
     */
    @Override
    public void updateObjectTimeout(String key, long timeout) {
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            if (getObjectTimeout(key) != SaTokenDao.NEVER_EXPIRE) {
                objectRedisTemplate.persist(key);
            }
            return;
        }
        objectRedisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 使用非阻塞 SCAN 按前缀与关键字分页检索 Redis 中的会话或 Token 键集合。
     *
     * @param prefix 键前缀
     * @param keyword 模糊匹配关键字
     * @param start 起始下标
     * @param size 分页条数
     * @param sortType 是否正序排序
     * @return 匹配并分页后的键列表
     */
    @Override
    public List<String> searchData(String prefix, String keyword, int start, int size, boolean sortType) {
        String pattern = prefix + "*" + keyword + "*";
        ScanOptions options = ScanOptions.scanOptions().match(pattern).count(SCAN_BATCH_COUNT).build();
        List<String> list = new ArrayList<>();
        try (Cursor<String> cursor = stringRedisTemplate.scan(options)) {
            while (cursor.hasNext()) {
                list.add(cursor.next());
            }
        }
        return SaFoxUtil.searchList(list, start, size, sortType);
    }

    /**
     * 构建供 Sa-Token 使用的独立 StringRedisTemplate，避免影响业务模块的 Redis 模板配置。
     *
     * @param connectionFactory Redis 连接工厂
     * @return 字符串读写模板
     */
    private static StringRedisTemplate createStringRedisTemplate(RedisConnectionFactory connectionFactory) {
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(connectionFactory);
        template.afterPropertiesSet();
        return template;
    }

    /**
     * 构建供 Sa-Token 会话对象使用的 RedisTemplate，采用支持类型元数据与时间类型的 Jackson 序列化器。
     *
     * @param connectionFactory Redis 连接工厂
     * @return 对象读写模板
     */
    private static RedisTemplate<String, Object> createObjectRedisTemplate(RedisConnectionFactory connectionFactory) {
        StringRedisSerializer keySerializer = new StringRedisSerializer();
        GenericJackson2JsonRedisSerializer valueSerializer = createObjectSerializer();

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(keySerializer);
        template.setHashKeySerializer(keySerializer);
        template.setValueSerializer(valueSerializer);
        template.setHashValueSerializer(valueSerializer);
        template.afterPropertiesSet();
        return template;
    }

    /**
     * 构建兼容 SaSession 与 Java 8 时间类型的 Jackson 序列化器，忽略会触发反向查询的 timeout 计算属性。
     *
     * @return Jackson 对象序列化器
     */
    static GenericJackson2JsonRedisSerializer createObjectSerializer() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );
        objectMapper.addMixIn(SaSession.class, SaSessionJacksonMixIn.class);
        objectMapper.addMixIn(SaTerminalInfo.class, SaTerminalInfoJacksonMixIn.class);
        objectMapper.addHandler(new LegacyTerminalTypeHandler());

        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addSerializer(new LocalDateTimeSerializer(DATE_TIME_FORMATTER));
        timeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DATE_TIME_FORMATTER));
        timeModule.addSerializer(new LocalDateSerializer(DATE_FORMATTER));
        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DATE_FORMATTER));
        timeModule.addSerializer(new LocalTimeSerializer(TIME_FORMATTER));
        timeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(TIME_FORMATTER));
        objectMapper.registerModule(timeModule);

        return new GenericJackson2JsonRedisSerializer(objectMapper);
    }

    /**
     * SaSession Jackson 混入定义，序列化时忽略动态读取持久层的 timeout 属性。
     */
    @JsonIgnoreProperties({"timeout"})
    private abstract static class SaSessionJacksonMixIn {

        /**
         * 从旧账号会话的设备列表恢复在用令牌。
         *
         * @param terminalList 账号的登录设备列表
         */
        @JsonAlias("tokenSignList")
        abstract void setTerminalList(List<SaTerminalInfo> terminalList);
    }

    /**
     * 将旧账号会话中的令牌值和登录端写入新版设备对象。
     */
    private abstract static class SaTerminalInfoJacksonMixIn {

        /**
         * 保留既有设备的认证令牌。
         *
         * @param tokenValue 设备令牌
         * @return 登录设备
         */
        @JsonAlias("value")
        abstract SaTerminalInfo setTokenValue(String tokenValue);

        /**
         * 保留既有设备的浏览器或小程序类型。
         *
         * @param deviceType 登录端类型
         * @return 登录设备
         */
        @JsonAlias("device")
        abstract SaTerminalInfo setDeviceType(String deviceType);
    }

    /**
     * 兼容升级前保存的 Sa-Token 设备类型标识。
     */
    private static class LegacyTerminalTypeHandler extends DeserializationProblemHandler {

        /**
         * 仅在解析登录设备时识别旧版 TokenSign 类型标识。
         *
         * @param context Jackson 反序列化上下文
         * @param baseType 当前属性声明的类型
         * @param subTypeId Redis 中保存的设备类型标识
         * @param resolver Jackson 类型解析器
         * @param failureMessage Jackson 类型解析错误描述
         * @return 兼容后的设备类型，其他类型交由 Jackson 处理
         */
        @Override
        public JavaType handleUnknownTypeId(DeserializationContext context, JavaType baseType,
                String subTypeId, TypeIdResolver resolver, String failureMessage) {
            if (baseType.hasRawClass(SaTerminalInfo.class) && "cn.dev33.satoken.session.TokenSign".equals(subTypeId)) {
                return baseType;
            }
            return null;
        }
    }
}
