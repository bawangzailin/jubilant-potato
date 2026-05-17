package com.bjpowernode.api.service;

import com.bjpowernode.api.model.BidInfo;
import com.bjpowernode.api.pojo.BidInfoProduct;
import com.bjpowernode.api.pojo.InvestRecord;

import java.math.BigDecimal;
import java.util.List;

public interface InvestService {

    /*查询某个产品的投资记录*/
    List<BidInfoProduct> queryBidListByProductId(Integer productId,Integer pageNo,Integer pageSize);

    /*查询某个用户最近的投资记录*/
    List<InvestRecord> queryInvestRecordListByUserId(Integer userId, Integer pageNo, Integer pageSize);

    /*投资理财产品,int是投资的结果，1表示成功*/
    int investProduct(Integer uid, Integer productId, BigDecimal money);
}
