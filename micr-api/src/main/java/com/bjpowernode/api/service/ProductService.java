package com.bjpowernode.api.service;

import com.bjpowernode.api.model.ProductInfo;
import com.bjpowernode.api.pojo.MultiProduct;

import java.util.List;

public interface ProductService {
    /*按产品类型查询数据，支持分页*/
    List<ProductInfo> selectByTypeLimit(Integer ptype, Integer pageNo, Integer pageSize);

    /*某个产品类型的记录总数*/
    Integer countRecordNumsByType(Integer ptype);

    /*首页的多个产品数据查询*/
    MultiProduct queryIndexPageProducts();

    /*按id查询唯一产品信息*/
    ProductInfo queryProductInfoById(Integer id);
}
