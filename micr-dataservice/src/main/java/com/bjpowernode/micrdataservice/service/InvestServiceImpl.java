package com.bjpowernode.micrdataservice.service;

import com.bjpowernode.api.model.BidInfo;
import com.bjpowernode.api.model.FinanceAccount;
import com.bjpowernode.api.model.ProductInfo;
import com.bjpowernode.api.pojo.BidInfoProduct;
import com.bjpowernode.api.pojo.InvestRecord;
import com.bjpowernode.api.service.InvestService;
import com.bjpowernode.common.constants.YLBConstant;
import com.bjpowernode.common.util.CommonUtil;
import com.bjpowernode.micrdataservice.mapper.BidInfoMapper;
import com.bjpowernode.micrdataservice.mapper.FinanceAccountMapper;
import com.bjpowernode.micrdataservice.mapper.ProductInfoMapper;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@DubboService(interfaceClass = InvestService.class,version="1.0")
public class InvestServiceImpl implements InvestService {

    @Resource
    private BidInfoMapper bidInfoMapper;

    @Resource
    private FinanceAccountMapper financeAccountMapper;

    @Resource
    private ProductInfoMapper productInfoMapper;

    @Override
    public List<BidInfoProduct> queryBidListByProductId(Integer productId, Integer pageNo, Integer pageSize) {
        List<BidInfoProduct> bidInfoProductList = new ArrayList<>();
        if(productId != null && productId>0){
            pageNo= CommonUtil.defaultPageNo(pageNo);
            pageSize= CommonUtil.defaultPageSize(pageSize);
            int offset = (pageNo-1)*pageSize;
            bidInfoProductList = bidInfoMapper.selectByProductId(productId,offset,pageSize);
        }
        return bidInfoProductList;
    }

    @Override
    public List<InvestRecord> queryInvestRecordListByUserId(Integer uid, Integer pageNo, Integer pageSize) {
        List<InvestRecord> InvestRecordList = new ArrayList<>();
        if(uid != null && uid>0){
            pageNo= CommonUtil.defaultPageNo(pageNo);
            pageSize= CommonUtil.defaultPageSize(pageSize);
            int offset = (pageNo-1)*pageSize;
            InvestRecordList=bidInfoMapper.selectByUid(uid,offset,pageSize);
        }
        return InvestRecordList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int investProduct(Integer uid, Integer productId, BigDecimal money) {
        int result=0;
        int rows=0;
        /*依旧参数验证*/
        if(uid!=null && uid>0 && productId!=null && productId>0
                && money!=null && money.intValue()%100==0 && money.intValue()>=100){

            //查询账户金额
            FinanceAccount account=financeAccountMapper.selectByUidForUpdate(uid);
            if(account!=null){
                if(CommonUtil.ge(account.getAvailableMoney(),money)){
                    //资金满足购买要求
                    //检查产品是否可以购买
                    ProductInfo productInfo=productInfoMapper.selectById(productId);
                    if(productInfo!=null && productInfo.getProductStatus()== YLBConstant.PRODUCT_STATUS_SELLING){
                        if(CommonUtil.ge(productInfo.getLeftProductMoney(),money)
                                && CommonUtil.ge(productInfo.getBidMaxLimit(),money)
                                    &&CommonUtil.ge(money,productInfo.getBidMinLimit())){

                            //扣除账户资金
                            rows=financeAccountMapper.updateAvailableMoneyByInvest(uid,money);
                            if(rows<1){
                                throw new RuntimeException("投资更新账户失败");
                            }
                            //扣除产品剩余可投资金额
                            rows=productInfoMapper.updateLeftProductMoney(productId,money);
                            if(rows<1){
                                throw new RuntimeException("更新产品剩余金额失败");
                            }
                            //创建投资记录
                            BidInfo bidInfo=new BidInfo();
                            bidInfo.setBidMoney(money);
                            bidInfo.setBidStatus(YLBConstant.INVEST_STATUS_SUCC);
                            bidInfo.setBidTime(new Date());
                            bidInfo.setUid(uid);
                            bidInfo.setProductId(productId);
                            bidInfoMapper.insertSelective(bidInfo);

                            //判断产品是否卖完
                            ProductInfo dbProductInfo=productInfoMapper.selectById(productId);
                            if(dbProductInfo.getLeftProductMoney().compareTo(BigDecimal.ZERO)==0){
                                rows=productInfoMapper.updateSelledStatus(productId);
                                if(rows<1){
                                    throw new RuntimeException("产品满标更新失败");
                                }
                            }
                            //投资成功
                            result=1;


                        }else{
                            result=5; //产品剩余金额不足
                        }
                    }else{
                        result=4; //理财产品不存在
                    }
                }else{
                    result=3; //资金不足
                }
            }else{
                result=2; //资金账户不存在
            }
        }
        return result;
    }
}
