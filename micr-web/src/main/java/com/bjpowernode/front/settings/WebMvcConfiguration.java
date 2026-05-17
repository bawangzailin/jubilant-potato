package com.bjpowernode.front.settings;

import com.bjpowernode.common.util.JwtUtil;
import com.bjpowernode.front.interceptor.TokenInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Value("${jwt.SecretKey}")
    private String secretKey;

    /*对指定url的请求加token拦截器，验证token的合法性*/
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        TokenInterceptor tokenInterceptor = new TokenInterceptor(secretKey);
        String[] addPath=new String[]{
                "/v1/user/realname",
                "/v1/user/usercenter",
        };
        registry.addInterceptor(tokenInterceptor)
                .addPathPatterns(addPath);
    }

    /*处理跨域*/
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        System.out.println("================addCorsMappings=========");
        //addMapping:要处理的请求地址,拦截这些地址,使用跨域处理逻辑
        registry.addMapping( "/**")
                .allowedOriginPatterns("http://localhost:8080")  //可跨域的域名，可以为*
                .allowedMethods("GET", "HEAD", "POST", "PUT", "DELETE", "OPTIONS")
                .allowCredentials(true)
                .maxAge(3600)
                //支持跨域的请求头，在请求头中包含哪些数据时可以跨域
                .allowedHeaders("*");
    }
}
