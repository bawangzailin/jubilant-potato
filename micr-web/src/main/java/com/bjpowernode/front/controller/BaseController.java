package com.bjpowernode.front.controller;

import com.bjpowernode.api.service.*;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.data.redis.core.StringRedisTemplate;


public class BaseController {
    /*作为所有controller的父类，声明一些公共的方法，成员变量等*/

    /*平台信息服务*/
    @DubboReference(interfaceClass = PlatBaseInfoService.class,version = "1.0") //通过dubbo获取接口的实体类，因为这些接口都已被注册并实现
    protected PlatBaseInfoService platBaseInfoService;

    /*产品信息服务*/
    @DubboReference(interfaceClass = ProductService.class,version="1.0")
    protected ProductService productService;

    /*投资服务*/
    @DubboReference(interfaceClass = InvestService.class,version = "1.0")
    protected InvestService investService;

    /*用户服务*/
    @DubboReference(interfaceClass = UserService.class,version="1.0")
    protected UserService userService;

    /*充值服务*/
    @DubboReference(interfaceClass = RechargeService.class,version="1.0")
    protected RechargeService rechargeService;

    @Resource
    protected StringRedisTemplate stringRedisTemplate;
}
