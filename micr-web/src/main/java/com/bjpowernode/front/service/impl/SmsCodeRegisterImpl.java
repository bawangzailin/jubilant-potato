package com.bjpowernode.front.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.dysmsapi20170525.models.SendSmsResponseBody;
import com.bjpowernode.common.constants.RedisKey;
import com.bjpowernode.front.config.alicloudSmsConfig;
import com.bjpowernode.front.service.SmsService;
import com.google.gson.JsonObject;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.aliyun.teaopenapi.models.Config;

import java.util.concurrent.TimeUnit;

@Service(value="smsCodeRegisterImpl")
public class SmsCodeRegisterImpl implements SmsService {

    @Resource
    private alicloudSmsConfig smsConfig;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    //发送短信需要创建Client类并传入Config参数
    private Client createClient() throws Exception {
        Config config = new Config()
                .setAccessKeyId(smsConfig.getAccessKeyId())
                .setAccessKeySecret(smsConfig.getAccessKeySecret())
                .setEndpoint(smsConfig.getEndpoint());
        return new Client(config);
    }

    //发送短信验证码
    @Override
    public boolean sendSms(String phone) {
        boolean send=false;
        try{
            //发送注册短信
            String RegistryCode= RandomStringUtils.random(4,false,true);
            System.out.println("短信验证码:"+RegistryCode);

            String templateParam = String.format("{\"code\":\"%s\",\"min\":\"%s\"}", RegistryCode, 3);

            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(phone)          // 接收手机号
                    .setSignName(smsConfig.getSignName()) // 短信签名
                    .setTemplateCode(smsConfig.getTemplateCode()) // 模板CODE（不变）
                    .setTemplateParam(templateParam); // 动态参数（只改这里的值）

            Client client = createClient();
            // SendSmsResponse response=client.sendSms(request); //发送请求并接收返回数据
            // SendSmsResponseBody body = response.getBody();   //获取数据体

            String text="{\"Message\":\"OK\",\"Model\":{\"RequestId\":\"58c9ce06-4e35-47d5-9cc1-53465e969f61\",\"BizId\":\"272724273643003304^0\"},\"Code\":\"OK\",\"Success\":true}";
            JSONObject jsonObject=JSONObject.parseObject(text);

            if("OK".equals(jsonObject.getString("Code"))){
                //短信发送成功
                send=true;

                //把短信验证码存入redis
                String key= RedisKey.KEY_SMS_CODE_REG+phone;
                stringRedisTemplate.boundValueOps(key).set(RegistryCode,3, TimeUnit.MINUTES);

            }
        }catch (Exception e){
            e.printStackTrace();
            System.err.println("短信发送异常，原因：" + e.getMessage());
        }
        return send;
    }

    @Override
    public boolean checkSms(String phone, String code) {
        String key=RedisKey.KEY_SMS_CODE_REG+phone;
        if(stringRedisTemplate.hasKey(key)){
            String SmsCode=stringRedisTemplate.opsForValue().get(key);
            if(code.equals(SmsCode)){
                return true;
            }
        }
        return false;
    }
}
