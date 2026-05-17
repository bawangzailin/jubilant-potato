package com.bjpowernode.front.controller;

import com.bjpowernode.common.constants.RedisKey;
import com.bjpowernode.common.enums.RCode;
import com.bjpowernode.common.util.CommonUtil;
import com.bjpowernode.front.service.SmsService;
import com.bjpowernode.front.view.RespResult;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "短信业务")
@RestController
@RequestMapping("/v1/sms")
public class SmsController extends BaseController {

    @Resource(name="smsCodeRegisterImpl")
    private  SmsService smsRegisterService;

    @Resource(name="smsCodeLoginImpl")
    private SmsService smsLoginService;

    /*发送注册验证码短信*/
    @GetMapping("/code/register")
    public RespResult sendCodeRegister(@RequestParam("phone") String phone) {
        RespResult result = RespResult.fail();

        if(CommonUtil.checkPhone(phone)){
            //判断redis中是否有可用的验证码
            String key= RedisKey.KEY_SMS_CODE_REG+phone;
            if(stringRedisTemplate.hasKey(key)){
                result=RespResult.ok();
                result.setRCode(RCode.SMS_CODE_CAN_USE);
            }else{
                boolean isSuccess =smsRegisterService.sendSms(phone);
                if(isSuccess){
                    result=RespResult.ok();
                }
            }
        }else{
            result.setRCode(RCode.PHONE_FORMAT_ERROR);
        }
        return result;
    }

    /*发送登录验证码短信*/
    @GetMapping("/code/login")
    public RespResult sendCodeLogin(@RequestParam("phone") String phone) {
        RespResult result = RespResult.fail();

        if(CommonUtil.checkPhone(phone)){
            //判断redis中是否有可用的验证码
            String key= RedisKey.KEY_SMS_CODE_LOGIN+phone;
            if(stringRedisTemplate.hasKey(key)){
                result=RespResult.ok();
                result.setRCode(RCode.SMS_CODE_CAN_USE);
            }else{
                boolean isSuccess =smsLoginService.sendSms(phone);
                if(isSuccess){
                    result=RespResult.ok();
                }
            }
        }else{
            result.setRCode(RCode.PHONE_FORMAT_ERROR);
        }
        return result;
    }
}
