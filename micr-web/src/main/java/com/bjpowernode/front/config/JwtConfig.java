package com.bjpowernode.front.config;

import com.bjpowernode.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {

    // 从 yml 读取密钥
    @Value("${jwt.SecretKey}")
    private String jwtSecret;

    // 创建 JwtUtil Bean → 给全局使用
    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil(jwtSecret);
    }
}
