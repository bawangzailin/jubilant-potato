package com.bjpowernode.common.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.apache.commons.lang3.time.DateUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class JwtUtil {

    private SecretKey key;

    public JwtUtil(String key){
        this.key = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }

    //创建jwt
    public String CreateJwt(Map<String, Object> claims,Integer minute) throws Exception{
        Date now = new Date();
        SecretKey secretKey = this.key;
        String jwt=Jwts.builder().signWith(SignatureAlgorithm.HS256, secretKey)
                .setClaims(claims)
                .setExpiration(DateUtils.addMinutes(now, minute))
                .setIssuedAt(now)
                .setId(UUID.randomUUID().toString().replaceAll("-","").toUpperCase())
                .compact();
        return jwt;
    }

    //读取jwt
    public Claims ReadJwt(String jwt) throws Exception{
        Claims body = Jwts.parserBuilder().setSigningKey(this.key)
                .build().parseClaimsJws(jwt).getBody();
        return body;
    }

    // 获取过期时间（毫秒）
    public long getExpireMs(String token) throws Exception {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(this.key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getExpiration().getTime(); // 直接返回毫秒时间戳
    }
}
