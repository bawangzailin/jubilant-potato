package com.bjpowernode.front.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.bjpowernode.api.service.UserService;
import com.bjpowernode.common.util.HttpClientUtils;
import com.bjpowernode.front.config.RealNameConfig;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
public class RealnameServiceImpl {

    @Resource
    private RealNameConfig realNameConfig;

    @DubboReference(interfaceClass = UserService.class,version = "1.0")
    private UserService userService;

    /**true:认证通过*/
    public boolean handleRealname(String phone,String name,String idCard){
        boolean res=false;
        Map<String,String> params=new HashMap<>();
        params.put("realname",name);
        params.put("cardNo",idCard);
        try {
            //String resp=HttpClientUtils.doGet(realNameConfig.getUrl(), params);
            String resp ="{\n" +
                    "    \"code\": \"10000\",\n" +
                    "    \"charge\": false,\n" +
                    "    \"remain\": 1305,\n" +
                    "    \"msg\": \"查询成功\",\n" +
                    "    \"result\": {\n" +
                    "        \"error_code\": 0,\n" +
                    "        \"reason\": \"成功\",\n" +
                    "        \"result\": {\n" +
                    "            \"realname\": \""+name+"\",\n" +
                    "            \"idcard\": \"350721197702134399\",\n" +
                    "            \"isok\": true\n" +
                    "        }\n" +
                    "    }\n" +
                    "}";
            if(StringUtils.hasText(resp)){
                JSONObject responseObject=JSONObject.parseObject(resp);
                if("10000".equals(responseObject.getString("code"))){
                    //解析result
                    res=responseObject.getJSONObject("result")
                            .getJSONObject("result")
                            .getBooleanValue("isOk");
                    //处理更新数据库
                    res=userService.modifyRealname(phone,name,idCard);
                }

            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return res;
    }
}
