package com.guoxiaopeng.springboot.common.util;

import com.guoxiaopeng.springboot.config.AppProperties;
import com.guoxiaopeng.springboot.security.LoginUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 生成与解析工具。
 *
 * <p>相比旧版是「静态类 + 常量密钥 + 24 小时写死」：
 * <ul>
 *   <li>密钥、有效期改为从配置读取，可随环境变化；</li>
 *   <li>载荷里带上 userId / role，前端无需再额外请求即可展示角色；</li>
 *   <li>解析失败统一交给上层包装成 401。</li>
 * </ul>
 */
@Component
public class JwtUtils {

    /** 载荷字段名常量，避免各处手写字符串 */
    public static final String CLAIM_USER_ID = "uid";
    public static final String CLAIM_USERNAME = "username";
    public static final String CLAIM_ROLE = "role";

    private final Key secretKey;
    private final long expirationMillis;

    public JwtUtils(AppProperties properties) {
        String secret = properties.getJwt().getSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret 长度必须大于等于 32 字节（HS256 要求）");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMillis = properties.getJwt().getExpireHours() * 3600L * 1000L;
    }

    /**
     * 生成令牌。
     */
    public String generate(LoginUser user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_USER_ID, user.userId());
        claims.put(CLAIM_USERNAME, user.username());
        claims.put(CLAIM_ROLE, user.role());
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.username())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + expirationMillis))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析令牌，失败抛出 JJWT 自身的异常（过期 / 篡改 / 格式错误），由调用方统一转 401。
     */
    public LoginUser parse(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        Object uid = claims.get(CLAIM_USER_ID);
        Long userId = uid == null ? null : Long.valueOf(String.valueOf(uid));
        return new LoginUser(userId,
                claims.get(CLAIM_USERNAME, String.class),
                claims.get(CLAIM_ROLE, String.class));
    }
}
