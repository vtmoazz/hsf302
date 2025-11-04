package org.example.practicepefa25.config;

import org.example.practicepefa25.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebConfig - Cấu hình Spring MVC
 * Đăng ký LoginInterceptor để check authentication
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")  // Áp dụng cho TẤT CẢ các URL
                .excludePathPatterns(    // NGOẠI TRỪ các URL sau:
                        "/",             // Trang chủ
                        "/login",        // Trang login
                        "/css/**",       // Static CSS
                        "/js/**",        // Static JS
                        "/images/**",    // Static Images
                        "/static/**"     // Thư mục static chung
                );
    }
}