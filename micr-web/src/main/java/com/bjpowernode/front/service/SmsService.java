package com.bjpowernode.front.service;

public interface SmsService {

    /**
     * @param phone 手机号
     * return true:发送成功
     */
    boolean sendSms(String phone);

    /**
     * @param phone 手机号
     * @param code  验证码
     * @return true:验证成功
     */
    boolean checkSms(String phone,String code);
}
