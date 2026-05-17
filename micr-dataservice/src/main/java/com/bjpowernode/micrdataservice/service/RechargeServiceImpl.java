package com.bjpowernode.micrdataservice.service;

import com.bjpowernode.api.model.RechargeRecord;
import com.bjpowernode.api.service.RechargeService;
import com.bjpowernode.common.constants.YLBConstant;
import com.bjpowernode.common.util.CommonUtil;
import com.bjpowernode.micrdataservice.mapper.FinanceAccountMapper;
import com.bjpowernode.micrdataservice.mapper.RechargeRecordMapper;
import jakarta.annotation.Resource;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@DubboService(interfaceClass = RechargeService.class,version="1.0")
public class RechargeServiceImpl implements RechargeService {

    @Resource
    private RechargeRecordMapper rechargeRecordMapper;

    @Resource
    private FinanceAccountMapper financeAccountMapper;

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Override
    public List<RechargeRecord> queryByUid(Integer uid, Integer pageNo, Integer pageSize) {
        List<RechargeRecord> records=new ArrayList<>();
        if(uid!=null&&uid>0){
            pageNo= CommonUtil.defaultPageNo(pageNo);
            pageSize= CommonUtil.defaultPageSize(pageSize);
            int offset=(pageNo-1)*pageSize;
            records=rechargeRecordMapper.selectByUid(uid,offset,pageSize);
        }
        return records;
    }

    @Override
    public int addRechargeRecord(RechargeRecord record) {
        return rechargeRecordMapper.insertSelective(record);
    }

    /*处理后续充值*/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized int handleKQNotify(String orderId, String payAmount, String payResult) {
        int result=0; //订单不存在
        int rows;
        //查询订单
        RechargeRecord record=rechargeRecordMapper.selectByRechargeNo(orderId);
        if(record!=null){
            if(record.getRechargeStatus()== YLBConstant.RECHARGE_STATUS_PROCESSING){
                //判断金额是否一致
                String fen=record.getRechargeMoney().multiply(new BigDecimal(100))
                        .stripTrailingZeros().toPlainString();
                if(fen.equals(payAmount)){
                    //金额一致
                    if("10".equals(payResult)){  //快钱给出的充值结果状态码，成功为10，失败为11
                        rows=financeAccountMapper.updateAvailableMoneyByRecharge(record.getUid(),record.getRechargeMoney());
                        if(rows<1){
                            throw new RuntimeException("更新资金账户失败");
                        }
                        rows=rechargeRecordMapper.updateStatus(record.getId(),YLBConstant.RECHARGE_STATUS_SUCCESS);
                        if(rows<1){
                            throw new RuntimeException("更新充值记录状态失败");
                        }
                        result=1;
                    }else{
                        rows=rechargeRecordMapper.updateStatus(record.getId(),YLBConstant.RECHARGE_STATUS_FAIL);
                        if(rows<1){
                            throw new RuntimeException("更新充值记录状态失败");
                        }
                        result=2; //充值失败
                    }
                }else{
                    result=4; //金额不一致
                }
            }else{
                result=3; //订单已经处理过了
            }
        }
        return result;
    }
}
