package com.bjpowernode.micrdataservice.service;

import com.bjpowernode.api.model.ProductInfo;
import com.bjpowernode.api.pojo.MultiProduct;
import com.bjpowernode.api.service.ProductService;
import com.bjpowernode.common.constants.YLBConstant;
import com.bjpowernode.common.util.CommonUtil;
import com.bjpowernode.micrdataservice.mapper.ProductInfoMapper;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboService;

import java.util.ArrayList;
import java.util.List;

@DubboService(interfaceClass = ProductService.class,version="1.0")
public class ProductServiceImpl implements ProductService {

    @Resource
    private ProductInfoMapper productInfoMapper;


    /*实现api中的产品信息功能接口，查询产品信息我们要用到productinfo表，所以要注入一个对应的mapper，用它包含的查询方法得到我们想要的信息。因为我们要查数据库*/
    /*按类型分类查询产品*/
    @Override
    public List<ProductInfo> selectByTypeLimit(Integer ptype, Integer pageNo, Integer pageSize) {

        List<ProductInfo> productInfos=new ArrayList<>();
        if(ptype==0||ptype==1||ptype==2){
            pageNo= CommonUtil.defaultPageNo(pageNo);
            pageSize= CommonUtil.defaultPageSize(pageSize);
            int offset=(pageNo-1)*pageSize;
            productInfos=productInfoMapper.selectByTypeLimit(ptype,offset,pageSize);
        }
        return productInfos;
    }

    /*某个产品类型的记录总数*/
    @Override
    public Integer countRecordNumsByType(Integer ptype) {
        Integer counts=0;
        if(ptype==0||ptype==1||ptype==2){
            counts=productInfoMapper.selectCountByType(ptype);
        }
        return counts;

    }

    /*查询首页产品数据*/

    @Override
    public MultiProduct queryIndexPageProducts() {
        MultiProduct result=new MultiProduct();

        List<ProductInfo> XinShouList=productInfoMapper.selectByTypeLimit(
                YLBConstant.PRODUCT_TYPE_XINSHOUBAO,0,1);
        List<ProductInfo> YouXuanList=productInfoMapper.selectByTypeLimit(
                YLBConstant.PRODUCT_TYPE_YOUXUANBAO,0,3);
        List<ProductInfo> SanBiaoList=productInfoMapper.selectByTypeLimit(
                YLBConstant.PRODUCT_TYPE_SANBIAOBAO,0,3);

        result.setXinShouBao(XinShouList);
        result.setYouXuan(YouXuanList);
        result.setSanBiao(SanBiaoList);

        return result;
    }

    /*查询单个产品数据*/
    @Override
    public ProductInfo queryProductInfoById(Integer id) {
        ProductInfo productInfo=new ProductInfo();
        if(id!=null&&id>0){
            productInfo=productInfoMapper.selectById(id);
        }
        return productInfo;
    }
}
