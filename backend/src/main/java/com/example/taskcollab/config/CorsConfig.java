package com.example.taskcollab.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置：前后端分离，前端 dev 服务器（如 5173）直接访问后端 8080。
 * 演示环境放开常见来源；生产应收敛为具体域名白名单。
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * 全局跨域映射：允许携带凭证、常见请求方法与任意请求头，预检结果缓存 1 小时。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
