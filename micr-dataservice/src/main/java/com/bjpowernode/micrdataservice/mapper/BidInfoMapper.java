package com.bjpowernode.micrdataservice.mapper;

import com.bjpowernode.api.model.BidInfo;
import com.bjpowernode.api.pojo.BidInfoProduct;
import com.bjpowernode.api.pojo.InvestRecord;
import org.apache.dubbo.remoting.http12.rest.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BidInfoMapper {

    /*累计成交金额*/
    BigDecimal selectSumBidMoney();

    /*查询对某个产品所有的投资记录*/
    List<BidInfoProduct> selectByProductId(@Param("productId")Integer productId,
                                           @Param("offset")int offset,
                                           @Param("rows") int rows);
    /*查询某个用户的投资记录*/
    List<InvestRecord> selectByUid(@Param("uid") Integer uid,
                                   @Param("offset") Integer offset,
                                   @Param("pageSize") Integer pageSize);

    /*某个产品的投资记录*/
    List<BidInfo> selectFullProduct(@Param("productId") Integer productId);

    int deleteByPrimaryKey(Integer id);

    int insert(BidInfo record);

    int insertSelective(BidInfo record);

    BidInfo selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(BidInfo record);

    int updateByPrimaryKey(BidInfo record);
}