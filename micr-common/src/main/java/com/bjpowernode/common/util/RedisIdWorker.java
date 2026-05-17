package com.bjpowernode.common.util;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/*
* redis全局id生成器
* */
@Component
public class RedisIdWorker {

    /*
    * 生成时间戳
    * */
    private static final long Begin_TimeStamp=1577836800L;
    /*
    * 序列号位数
    * */
    private static final int COUNT_BITS=32;
    private StringRedisTemplate stringRedisTemplate;

    public long nextId(String keyPrefix){
        //1.生成时间戳
        LocalDateTime now = LocalDateTime.now();
        long second = now.toEpochSecond(ZoneOffset.UTC);
        long timestamp=second-Begin_TimeStamp;
        //2.生成序列号
        String date=now.format(DateTimeFormatter.ofPattern("yyyy:MM:dd")); //便于模糊查找key
        long count=stringRedisTemplate.opsForValue().increment("icr:"+keyPrefix+":"+date);
        //3.拼接并返回

        return timestamp << COUNT_BITS | count;
    }
}
