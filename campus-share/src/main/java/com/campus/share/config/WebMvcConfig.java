package com.campus.share.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射，让 /uploads/** 和 /api/v1/uploads/** 路径都可以访问到上传的文件
        registry.addResourceHandler("/uploads/**", "/api/v1/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
