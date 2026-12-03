package com.example.taskcollab.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 鉴权配置：基于路由拦截器实现「未登录拦截」与「管理员接口角色校验」。
 *
 * 拦截规则：
 *  1. 登录/注册、接口文档等公共路径放行；
 *  2. 其它所有接口必须登录（Sa-Token 默认校验，未登录抛 NotLoginException）；
 *  3. /admin/** 额外要求 ADMIN 角色（越权防护的最后一道服务端闸门）。
 *
 * 说明：数据级越权（如用户 A 访问用户 B 的任务）在 Service 层通过
 * 校验任务归属 userId 二次防护，见 TaskServiceImpl。
 */
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    /** 无需登录即可访问的公共路径 */
    private static final String[] EXCLUDE_PATHS = {
            "/auth/login",
            "/auth/register",
            "/doc.html",
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/webjars/**",
            "/favicon.ico",
            "/error"
    };

    /**
     * 注册 Sa-Token 拦截器：对非公共路径统一校验登录，对 /admin/** 追加 ADMIN 角色校验。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 除公共路径外，全部要求登录
            SaRouter.match("/**")
                    .notMatch(EXCLUDE_PATHS)
                    .check(r -> StpUtil.checkLogin());

            // 管理端接口要求 ADMIN 角色
            SaRouter.match("/admin/**")
                    .check(r -> StpUtil.checkRole("ADMIN"));
        })).addPathPatterns("/**");
    }
}
