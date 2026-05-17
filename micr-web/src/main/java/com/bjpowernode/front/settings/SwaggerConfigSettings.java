package com.bjpowernode.front.settings;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License ;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfigSettings {

    @Bean
    public OpenAPI customOpenAPI() {
        //创建api信息，接口文档的总体描述
        OpenAPI openAPI = new OpenAPI();
        Info info = new Info()
                .title("动力节点金融项目")
                .version("1.0")
                .description("前后端分离微服务项目");
        //设置使用的info
        openAPI.setInfo(info);
        return openAPI;
    }
}
