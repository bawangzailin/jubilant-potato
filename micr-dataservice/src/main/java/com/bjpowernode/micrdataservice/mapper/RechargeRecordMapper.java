package com.bjpowernode.micrdataservice.mapper;

import com.bjpowernode.api.model.RechargeRecord;
import org.apache.dubbo.remoting.http12.rest.Param;

import java.util.List;

public interface RechargeRecordMapper {
    /*查询充值记录*/
    List<RechargeRecord> selectByUid(@Param("uid") Integer uid
            , @Param("offset") int offset
            , @Param("rows") Integer rows);

    /*查询订单号对应的充值记录*/
    RechargeRecord selectByRechargeNo(@Param("orderId") String orderId);

    /*更新状态*/
    int updateStatus(@Param("id") Integer id,
                     @Param("rechargeStatus") int rechargeStatus);

    int deleteByPrimaryKey(Integer id);

    int insert(RechargeRecord record);

    int insertSelective(RechargeRecord record);

    RechargeRecord selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(RechargeRecord record);

    int updateByPrimaryKey(RechargeRecord record);
}