package com.qust.config;

import com.qust.interceptor.HeaderHandlerInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * @author dpter
 * @createDate 2022/5/8
 * @description
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private HeaderHandlerInterceptor handlerInterceptor;


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(handlerInterceptor)
                .excludePathPatterns("/user/login");
        WebMvcConfigurer.super.addInterceptors(registry);
    }
}
