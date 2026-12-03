package com.example.taskcollab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密器：使用 BCrypt（自带随机盐，单向不可逆），满足“密码不得明文存储”要求。
 * 仅引入 spring-security-crypto 模块，不启用 Spring Security 过滤器链，鉴权交给 Sa-Token。
 */
@Configuration
public class PasswordConfig {

    /**
     * 提供全局唯一的 BCrypt 密码加密器，供注册时加密、登录时 matches 校验复用。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
