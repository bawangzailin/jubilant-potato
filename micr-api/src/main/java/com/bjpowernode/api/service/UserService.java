package com.bjpowernode.api.service;

import com.bjpowernode.api.model.User;
import com.bjpowernode.api.pojo.UserAccountInfo;

public interface UserService {

    /*判断手机号是否存在*/
    User queryByPhone(String phone);

    /*注册账户*/
    int userRegister(String phone, String pWord);

    /*登录*/
    User userLogin(String phone, String pWord);

    /*更新实名认证信息*/
    boolean modifyRealname(String phone, String name , String idCard);

    /*获取用户和资金信息*/
    UserAccountInfo queryUserAccountInfo(Integer uid);

    /*查询用户信息*/
    User queryById(Integer uid);
}
