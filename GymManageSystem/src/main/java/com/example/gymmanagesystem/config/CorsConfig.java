package com.example.gymmanagesystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    /**
     * 跨域配置
     * @param registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 所有接口
                .allowedOrigins("http://localhost:5173") // 前端地址
                .allowCredentials(true) // 允许携带cookie/session
                .allowedMethods("GET", "POST", "PUT", "DELETE") // 允许请求类型
                .allowedHeaders("*")
                .maxAge(3600);
    }
}