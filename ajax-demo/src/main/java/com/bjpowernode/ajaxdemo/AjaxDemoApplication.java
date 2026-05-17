package com.bjpowernode.ajaxdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@SpringBootApplication
public class AjaxDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(AjaxDemoApplication.class, args);
	}

	@Bean
	public CorsFilter corsFilter() {
		CorsConfiguration config = new CorsConfiguration();
		config.addAllowedOrigin("*"); // 允许所有来源
		config.addAllowedMethod("*"); // 允许所有请求方法（GET/POST/OPTIONS等）
		config.addAllowedHeader("*"); // 允许所有请求头
		config.setMaxAge(3600L);      // 预检缓存1小时

		// 应用到所有接口
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);

		return new CorsFilter(source);
	}
}
