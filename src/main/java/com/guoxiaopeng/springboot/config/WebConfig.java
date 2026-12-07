package com.guoxiaopeng.springboot.config;

import com.guoxiaopeng.springboot.security.JwtAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web 层统一配置：跨域、静态资源映射、鉴权拦截器。
 *
 * <p>注意：旧配置里 {@code spring.mvc.static-path-pattern=/**} 会把所有请求交给静态资源处理器，
 * 与 Controller 映射混在一起非常容易踩坑，这里改为只映射上传目录。
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AppProperties properties;
    private final JwtAuthInterceptor jwtAuthInterceptor;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // 使用 allowedOriginPatterns 而不是 allowedOrigins：
                // 1) 局域网 IP（如 192.168.x.x:5173）、手机调试、内网穿透访问都能通过；
                // 2) 鉴权走 Authorization 头而不是 Cookie，因此无需开启 allowCredentials。
                .allowedOriginPatterns(properties.getCors().origins())
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Authorization")
                .allowCredentials(false)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String dir = toFileLocation(properties.getUpload().getDir());
        String prefix = normalizePrefix(properties.getUpload().getUrlPrefix());
        // 新地址：/uploads/**
        registry.addResourceHandler(prefix + "/**").addResourceLocations(dir);
        // 兼容历史数据：旧头像 URL 是 /avatars/xxx.png
        registry.addResourceHandler("/avatars/**").addResourceLocations(dir + "avatars/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/error", "/uploads/**", "/avatars/**");
    }

    private String toFileLocation(String rawDir) {
        Path path = Paths.get(rawDir).toAbsolutePath().normalize();
        String value = path.toString().replace('\\', '/');
        if (!value.endsWith("/")) {
            value = value + "/";
        }
        return "file:" + value;
    }

    private String normalizePrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            return "/uploads";
        }
        return prefix.startsWith("/") ? prefix : "/" + prefix;
    }
}
