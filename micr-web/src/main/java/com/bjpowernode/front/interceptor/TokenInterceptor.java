package com.bjpowernode.front.interceptor;

import com.alibaba.fastjson2.JSONObject;
import com.bjpowernode.common.enums.RCode;
import com.bjpowernode.common.util.JwtUtil;
import com.bjpowernode.front.view.RespResult;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import java.io.PrintWriter;

public class TokenInterceptor implements HandlerInterceptor {

    private String Key;

    public TokenInterceptor(String secretKey) {
        this.Key = secretKey;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //如果是OPTIONS,不做处理，放行
        if("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        boolean RequestSend=false;
        try {
            //获取token的，进行验证
            String headerUid=request.getHeader("uid");
            String headerToken = request.getHeader("Authorization");
            if (StringUtils.hasText(headerToken)) {
                //Authorization
                //Bearer ${token}
                final String prefix = "Bearer ";
                if (headerToken.startsWith(prefix)) {
                    String jwt=headerToken.substring(prefix.length());
                    //读jwt
                    JwtUtil jwtUtil=new JwtUtil(Key);
                    Claims claims= jwtUtil.ReadJwt(jwt);
                    //获取jwt中的数据，uid
                    Integer jwtUid=claims.get("uid", Integer.class);
                    if(headerUid.equals(String.valueOf(jwtUid))) {
                        //发起请求的用户和token所属用户id一致，可以处理
                        RequestSend=true;
                    }
                }
            }
        }catch (Exception e) {
            RequestSend=false;
            e.printStackTrace();
        }
        //token没有验证通过
        if(!RequestSend){
            //返回json数据给前端
            RespResult result=RespResult.fail();
            result.setRCode(RCode.TOKEN_INVALID);
            //使用HttpServletResponse输出 json
            String respJson=JSONObject.toJSONString(result);
            response.setContentType("application/json;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.print(respJson);
            out.flush();
            out.close();
        }
        return RequestSend;
    }
}
