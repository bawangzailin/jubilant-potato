package com.bjpowernode.micrdataservice.service;

import com.bjpowernode.api.pojo.BaseInfo;
import com.bjpowernode.api.service.PlatBaseInfoService;
import com.bjpowernode.micrdataservice.mapper.BidInfoMapper;
import com.bjpowernode.micrdataservice.mapper.ProductInfoMapper;
import com.bjpowernode.micrdataservice.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboService;

import java.math.BigDecimal;

@DubboService(interfaceClass = PlatBaseInfoService.class,version = "1.0")
public class PlatBaseInfoServiceImpl implements PlatBaseInfoService {
    /*注入Mapper*/
    @Resource
    private UserMapper userMapper;

    @Resource
    private ProductInfoMapper productInfoMapper;

    @Resource
    private BidInfoMapper bidInfoMapper;

    @Override
    public BaseInfo queryPlatBaseInfo() {
        int registerUser=userMapper.selectCountUsers();

        BigDecimal avgRate=productInfoMapper.selectAvgRate();

        BigDecimal sumBidMoney=bidInfoMapper.selectSumBidMoney();

        BaseInfo baseInfo=new BaseInfo(avgRate,sumBidMoney,registerUser);

        return baseInfo;
    }
}
