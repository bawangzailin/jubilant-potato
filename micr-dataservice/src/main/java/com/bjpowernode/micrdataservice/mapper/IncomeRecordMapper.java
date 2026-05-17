package com.bjpowernode.micrdataservice.mapper;

import com.bjpowernode.api.model.IncomeRecord;
import org.apache.dubbo.remoting.http12.rest.Param;

import java.util.Date;
import java.util.List;

public interface IncomeRecordMapper {

    /*到期收益记录*/
    List<IncomeRecord> selectExpiredIncome(@Param("expireDate") Date expireDate);

    int deleteByPrimaryKey(Integer id);

    int insert(IncomeRecord record);

    int insertSelective(IncomeRecord record);

    IncomeRecord selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(IncomeRecord record);

    int updateByPrimaryKey(IncomeRecord record);

}