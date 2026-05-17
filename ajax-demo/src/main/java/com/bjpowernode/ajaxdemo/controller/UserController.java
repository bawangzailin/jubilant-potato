package com.bjpowernode.ajaxdemo.controller;

import com.bjpowernode.ajaxdemo.model.User;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(
        origins = "*",                    // 允许所有来源
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS}, // 包含预检
        allowedHeaders = "*",             // 允许所有请求头（关键：JSON请求需要）
        exposedHeaders = "*",             // 暴露所有响应头
        maxAge = 3600                     // 预检缓存1小时，避免重复发
)
public class UserController {

    /*Get请求*/
    @GetMapping("/user/query")
    public User queryUser(){
        System.out.println("===/user/query 接收前端的请求===");
        User user = new User(1001,"张三",18,"男");
        return user;
    }

    @GetMapping("/user/get")
    public User queryUser2(Integer id,String name){
        System.out.println("===/user/get 接收前端的请求====id-"+id+",name-"+name);
        User user = new User(2000,"李四",20,"男");
        return user;
    }

    /*
     * 前端是json格式的数据，例如{id：1，name：zhangsan}
     * 后端控制器方法，用java对象接收参数，加入@RequestBody
     *
     * 用requestbody将请求体中获取数据，转换成形参的对象
     *
     * 使用@RequestBody的要求:
     * 1.请求头:Content-Type:application/json
     * 2.发起的请求是post，请求数据是json格式
     * 3.服务器接收json转为对象，需要在对象类型的形参前面加上@RequestBody
     * */
    @PostMapping("/user/json")
    public User addUser(@RequestBody User user){
        System.out.println("===/user/add 接收前端的请求===="+user);
        User user1 = new User(1001,"王五",30,"男");
        return user;
    }
}
