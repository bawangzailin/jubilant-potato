package com.bjpowernode.micrdataservice.service;

import com.bjpowernode.api.model.BidInfo;
import com.bjpowernode.api.model.IncomeRecord;
import com.bjpowernode.api.model.ProductInfo;
import com.bjpowernode.api.service.IncomeService;
import com.bjpowernode.common.constants.YLBConstant;
import com.bjpowernode.micrdataservice.mapper.BidInfoMapper;
import com.bjpowernode.micrdataservice.mapper.FinanceAccountMapper;
import com.bjpowernode.micrdataservice.mapper.IncomeRecordMapper;
import com.bjpowernode.micrdataservice.mapper.ProductInfoMapper;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.checkerframework.checker.units.qual.Temperature;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@DubboService(interfaceClass = IncomeService.class,version="1.0")
public class IncomeServiceImpl implements IncomeService {

    @Resource
    private ProductInfoMapper productInfoMapper;

    @Resource
    private BidInfoMapper bidInfoMapper;

    @Resource
    private IncomeRecordMapper incomeRecordMapper;

    @Resource
    private FinanceAccountMapper financeAccountMapper;

    /*收益计划*/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized void generateIncomePlan() {

        //获取要处理的理财产品记录
        Date cur=new Date();
        Date endTime= DateUtils.truncate(cur, Calendar.DATE);
        Date beginTime= DateUtils.addDays(endTime, -1);
        List<ProductInfo> productInfoList= productInfoMapper.selectFullTimeProduct(beginTime,endTime);

        //查询每个满标产品的多个投资记录
        BigDecimal income=null;
        BigDecimal dayRate=null;
        BigDecimal cycle=null;
        Date incomeDate=null;
        int rows=0;
        for(ProductInfo productInfo:productInfoList){
            //日利率
            dayRate=productInfo.getRate().divide(new BigDecimal(365),10,BigDecimal.ROUND_HALF_UP)
                    .divide(new BigDecimal(100),10,BigDecimal.ROUND_HALF_UP);

            //产品类型不同，周期不同
            if(productInfo.getProductType()==YLBConstant.PRODUCT_TYPE_XINSHOUBAO) {
                cycle = new BigDecimal(productInfo.getCycle());
                incomeDate = DateUtils.addDays(productInfo.getProductFullTime(), 1 + productInfo.getCycle());
            }
            else{
                cycle=cycle.multiply(new BigDecimal(30));
                incomeDate=DateUtils.addDays(productInfo.getProductFullTime(),1+productInfo.getCycle()*30);
            }

            List<BidInfo> bidList= bidInfoMapper.selectFullProduct(productInfo.getId());
            //计算每笔投资的利息和投资时间
            for(BidInfo bidInfo:bidList){
                //利息=本金*利率*周期
                income=bidInfo.getBidMoney().multiply(dayRate).multiply(cycle);
                //创建收益记录
                IncomeRecord incomeRecord=new IncomeRecord();
                incomeRecord.setProductId(productInfo.getId());
                incomeRecord.setIncomeMoney(income);
                incomeRecord.setIncomeDate(incomeDate);
                incomeRecord.setBidId(bidInfo.getId());
                incomeRecord.setBidMoney(income);
                incomeRecord.setUid(bidInfo.getUid());
                incomeRecord.setIncomeStatus(YLBConstant.INCOME_STATUS_PLAN);
                incomeRecordMapper.insertSelective(incomeRecord);
            }

            //更新产品状态
            rows=productInfoMapper.updateProductStatus(productInfo.getId(),YLBConstant.PRODUCT_STATUS_PLAN);
            if(rows<1){
                throw new RuntimeException("生成收益计划，更新产品状态为2失败");
            }
        }
    }

    /*收益返还*/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized void generateIncomeBack() {
        //获取到期的收益记录
        Date expireDate=DateUtils.truncate(new Date(),Calendar.DATE);
        List<IncomeRecord> incomeRecordList=incomeRecordMapper.selectExpiredIncome(expireDate);

        //把每个收益进行返还
        int rows=0;
        for(IncomeRecord incomeRecord:incomeRecordList){
            rows=financeAccountMapper.updateAvailableMoneyByIncomeBack(incomeRecord.getUid(),
                    incomeRecord.getBidMoney(),incomeRecord.getIncomeMoney());
            if(rows<1){
                throw new RuntimeException("收益返还，更新账户资金失败");
            }

            //更新收益记录的状态为1
            incomeRecord.setIncomeStatus(YLBConstant.INCOME_STATUS_BACK);
            incomeRecordMapper.updateByPrimaryKeySelective(incomeRecord);
        }
    }
}
