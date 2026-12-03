package com.example.taskcollab.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档配置：在 Swagger UI 上支持填写 Authorization 头，方便直接调试受保护接口。
 */
@Configuration
public class OpenApiConfig {

    /**
     * 定义文档基本信息，并注册基于 Authorization 请求头的鉴权方案，便于在 Swagger UI 直接调试。
     */
    @Bean
    public OpenAPI taskCollabOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("任务协作管理系统 API")
                        .version("1.0.0")
                        .description("登录鉴权、任务管理、后台管理接口文档。受保护接口需先调用 /auth/login 获取 token，"
                                + "再点击右上角 Authorize 填入 token 值。"))
                .components(new Components().addSecuritySchemes("Authorization",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("Authorization")
                                .description("登录返回的 token（无需 Bearer 前缀）")))
                .addSecurityItem(new SecurityRequirement().addList("Authorization"));
    }
}
