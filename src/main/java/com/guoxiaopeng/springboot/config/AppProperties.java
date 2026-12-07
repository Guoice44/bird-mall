package com.guoxiaopeng.springboot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 业务配置项，映射 application.yml 中的 {@code app.*}。
 *
 * <p>把 JWT 密钥、上传目录、跨域白名单这类「会随环境变化」的参数集中管理，
 * 不再硬编码在 Java 代码里（旧代码把密钥、{@code D:/uploads}、{@code localhost:8080} 都写死了）。
 */
@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Upload upload = new Upload();
    private Cors cors = new Cors();
    private Mail mail = new Mail();

    @Data
    public static class Jwt {
        /** HS256 签名密钥，必须 >= 32 字节 */
        private String secret;
        /** 令牌有效期（小时） */
        private int expireHours = 24;
    }

    @Data
    public static class Upload {
        /** 本地物理存储目录 */
        private String dir;
        /** 对外访问前缀，默认 /uploads */
        private String urlPrefix = "/uploads";
        /** 单张图片大小上限（MB） */
        private int maxSizeMb = 5;
    }

    @Data
    public static class Cors {
        /** 逗号分隔的允许来源 */
        private String allowedOrigins = "";

        public String[] origins() {
            if (allowedOrigins == null || allowedOrigins.isBlank()) {
                return new String[]{"http://localhost:5173"};
            }
            return allowedOrigins.split(",");
        }
    }

    /**
     * 邮件配置：找回密码验证码。
     *
     * <p>authCode 为空时不真正发信，而是把验证码打印到后端日志（开发模式），
     * 配置成 QQ 邮箱的 SMTP 授权码后即可真实发送。
     */
    @Data
    public static class Mail {
        private String sender;
        private String authCode;
        /** 验证码有效期（分钟） */
        private int codeTtlMinutes = 10;
        /** 同一邮箱重发间隔（秒） */
        private int resendSeconds = 60;
        /** 单个验证码允许的最大错误次数 */
        private int maxAttempts = 5;

        public boolean enabled() {
            return authCode != null && !authCode.isBlank();
        }
    }
}
