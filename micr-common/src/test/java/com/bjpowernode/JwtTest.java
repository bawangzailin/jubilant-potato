package com.bjpowernode;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.junit.Test;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JwtTest {
    //创建jwt
    @Test
    public void testCreateJwt(){
        //String s=UUID.randomUUID().toString();
        //UUID.randomUUID().toString() 生成的字符串默认是带分隔符的
        //System.out.println("s="+s.replace("-",""));
        String key = "026d12d8e85f4dc7a6734914d05f1cc8";

        //创建SecretKey
        SecretKey secretKey = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));

        Date curDate = new Date();
        Map<String, Object> data = new HashMap<>();
        data.put("userId",1001);
        data.put("name","李四");
        data.put("role","经理");
        //创建Jwt，使用Jwts类
        String jwt=Jwts.builder().signWith(secretKey,SignatureAlgorithm.HS256)
                .setClaims(data)
                .setExpiration(DateUtils.addMinutes(new Date(), 10))  //设置过期时间
                .setIssuedAt(curDate)
                .setId(UUID.randomUUID().toString())
                .compact();

        System.out.println("jwt="+jwt);
    }

    @Test
    public void testReadJwt(){
        String jwt="eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoi57uP55CGIiwibmFtZSI6IuadjuWbmyIsInVzZXJJZCI6MTAwMSwiZXhwIjoxNzczNzQ5NjE5LCJpYXQiOjE3NzM3NDkwMTksImp0aSI6IjA4MzViMjE0LWM5MTYtNGJjNS1hM2YyLTAzODc2NjY0OWYwMCJ9.8xFtIQ_ZROH3b8IsNqhVbi0MFwzZTjlwqry_cUGRzDs";
        String key = "026d12d8e85f4dc7a6734914d05f1cc8";
        //创建SecretKey
        SecretKey secretKey = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));

        //解析jwt
        Jws<Claims> claims= Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(jwt);

        //读数据
        Claims body=claims.getBody();
        Integer userId=body.get("userId",Integer.class);
        String audience=body.getAudience();
        System.out.println("userId="+userId+",audience="+audience);

        Object uid=body.get("userId");
        System.out.println("uid="+uid);
        Object name=body.get("name");
        if(name!=null){
            String str=(String)name;
            System.out.println("name="+str);
        }
        String JwtId=body.getId();
        System.out.println("JwtId="+JwtId);

        Date expriation=body.getExpiration();
        System.out.println("过期时间="+expriation);
    }

    @Test
    public void test(){
        String name="";
        String idcard=null;
        System.out.println(StringUtils.isNotBlank(name));
        System.out.println(StringUtils.isNotBlank(idcard));
    }
}
