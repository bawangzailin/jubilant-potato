package com.bjpowernode.micrtask;

import com.bjpowernode.api.service.IncomeService;
import com.bjpowernode.common.util.HttpClientUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component("taskManager")
public class TaskManager {

    @DubboReference(interfaceClass = IncomeService.class,version="1.0")
    private IncomeService incomeService;
    /*@Scheduled(cron = "0/5 * * * * ?")
    public void testTask(){
        System.out.println("cron start"+new Date());
    }*/

    /*生成收益计划*/
    @Scheduled(cron="0 0 1 * * ?")
    public void invokeGenerateIncomePlan(){
        incomeService.generateIncomePlan();
    }

    @Scheduled(cron="0 0 2 * * ?")
    /*收益返还*/
    public void invokeGenerateIncomeBack(){
        incomeService.generateIncomeBack();
    }

    /*查询补单接口*/
    @Scheduled(cron="0 0/20 * * * ?")
    public void invokeKuaiQianQuery(){
        try {
            String url = "http://localhost:9000/pay/kq/rece/query";
            HttpClientUtils.doGet(url);
        }catch(Exception e){
            e.printStackTrace();
        }
    }
}
