package com.bjpowernode.micrdataservice.mapper;

import com.bjpowernode.api.model.ProductInfo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public interface ProductInfoMapper {
    /*利率平均值*/
    BigDecimal selectAvgRate();

    /*根据产品类型分页查询*/
    List<ProductInfo> selectByTypeLimit(@Param("ptype") Integer ptype,
                                        @Param("offset") Integer offset,
                                        @Param("rows") Integer rows);
    /*查询某种类型的产品总数*/
    Integer selectCountByType(@Param("ptype") Integer ptype);

    /*查询单个产品数据*/
    ProductInfo selectById(@Param("pid") Integer id);

    /*更新剩余可投资金额*/
    int updateLeftProductMoney(@Param("productId") Integer productId,
                               @Param("money") BigDecimal money);

    /*获取满标的产品列表(前一天)*/
    List<ProductInfo> selectFullTimeProduct(@Param("beginTime") Date beginTime,
                                            @Param("endTime") Date endTime);

    /*更新状态*/
    int updateProductStatus(@Param("id") Integer id,
                            @Param("newStatus") int newStatus);

    int updateSelledStatus(@Param("productId") Integer productId);
}