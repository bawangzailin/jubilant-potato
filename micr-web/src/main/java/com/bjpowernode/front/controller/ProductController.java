package com.bjpowernode.front.controller;

import com.bjpowernode.api.model.ProductInfo;
import com.bjpowernode.api.pojo.BidInfoProduct;
import com.bjpowernode.api.pojo.MultiProduct;
import com.bjpowernode.api.service.InvestService;
import com.bjpowernode.api.service.ProductService;
import com.bjpowernode.common.enums.RCode;
import com.bjpowernode.common.util.CommonUtil;
import com.bjpowernode.front.view.PageInfo;
import com.bjpowernode.front.view.RespResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name="理财产品功能")
@RestController
@RequestMapping("/v1")
public class ProductController extends BaseController {

    @Operation(summary="首页三类产品列表",description = "一个新手宝，三个优选宝，三个散标产品")
    @GetMapping("/product/index")
    public RespResult queryProductIndex(){
        RespResult result = RespResult.ok();

        MultiProduct multiProduct= productService.queryIndexPageProducts();
        result.setData(multiProduct);

        return result;
    }

    @Operation(summary="产品分页查询",description = "按产品类型分页查询")
    @GetMapping("/product/list")
    public RespResult queryProductByType(@RequestParam(name="ptype")Integer pType,
                                         @RequestParam(name="pageNo",required=false,defaultValue = "1")Integer pageNo,
                                         @RequestParam(name="pageSize",required=false,defaultValue = "9")Integer pageSize){
        RespResult result = RespResult.fail();

        if(pType !=null && (pType == 0 || pType == 1|| pType == 2 )){
            pageNo= CommonUtil.defaultPageNo(pageNo);
            pageSize= CommonUtil.defaultPageSize(pageSize);

            //分页处理，记录总数
            Integer recordNums=productService.countRecordNumsByType(pType);
            if(recordNums>0) {
                //产品集合
                List<ProductInfo> list = productService.selectByTypeLimit(pType, pageNo, pageSize);
                //构建pageInfo
                PageInfo page=new PageInfo(pageNo,pageSize,recordNums);

                result=RespResult.ok();
                result.setList(list);
                result.setPage(page);
            }
        }else{
            //请求参数有误
            result.setRCode(RCode.REQUEST_PRODUCT_TYPE_ERROR);
        }

        return result;
    }

    @Operation(summary="产品详情",description = "查询某个产品的详细信息和投资5条记录")
    @GetMapping("/product/info")
    public RespResult productDetail(@RequestParam(name="productId") Integer id){
        RespResult result = RespResult.fail();
        if(id!=null&&id>0){
            //投资产品查询
            ProductInfo productInfo= productService.queryProductInfoById(id);
            if(productInfo!=null){
                //查询投资记录
                List<BidInfoProduct> list= investService.queryBidListByProductId(id,1,5);
                result=RespResult.ok();
                result.setData(productInfo);
                result.setList(list);
            }else{
                result.setRCode(RCode.PRODUCT_OFFLINE_ERROR);
            }
        }
        return result;
    }
}
