package com.guoxiaopeng.springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 应用启动类。
 *
 * <p>说明：
 * 1. 所有 Mapper 都标注了 {@code @Mapper}，由 MyBatis 自动扫描，无需额外 @MapperScan；
 * 2. 所有 {@code @ConfigurationProperties} 类由 {@link ConfigurationPropertiesScan} 统一注册；
 * 3. 模块划分见包结构：common（基础设施）/ config（配置）/ security（鉴权）/ module（业务域）。
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class SpringbootApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringbootApplication.class, args);
    }
}
