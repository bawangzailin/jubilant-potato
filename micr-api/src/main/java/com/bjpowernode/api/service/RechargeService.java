package com.bjpowernode.api.service;

import com.bjpowernode.api.model.RechargeRecord;

import java.util.List;

public interface RechargeService {

    /*根据用户id查询用户的充值记录*/
    List<RechargeRecord> queryByUid(Integer uid, Integer pageNo, Integer pageSize);

    /*添加充值记录*/
    int addRechargeRecord(RechargeRecord record);

    /*处理后续充值*/
    int handleKQNotify(String orderId, String payAmount, String payResult);
}
