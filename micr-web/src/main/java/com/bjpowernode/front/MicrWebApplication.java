package com.bjpowernode.front;

import com.bjpowernode.common.util.JwtUtil;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.context.annotation.Bean;

@EnableDubbo
@SpringBootApplication(exclude = {JacksonAutoConfiguration.class})
public class MicrWebApplication {

	public static void main(String[] args) {
		SpringApplication.run(MicrWebApplication.class, args);
	}

}
