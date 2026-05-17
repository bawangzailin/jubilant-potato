package com.bjpowernode.micrpay.controller;

import com.alibaba.fastjson2.JSONObject;
import com.bjpowernode.api.model.User;
import com.bjpowernode.micrpay.service.KuaiQianService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.dubbo.config.annotation.Service;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/kq")
public class KuaiQianController {

    @Resource
    private KuaiQianService kuaiQianService;
    /*接收来自vue项目的支付充值请求*/
    @GetMapping("/rece/recharge")
    public String receFrontRechargeKQ(@RequestParam("uid") Integer uid,
                                      @RequestParam("rechargeMoney") BigDecimal rechargeMoney,
                                      Model model) {
        //默认是错误视图
        String view="err";
        if(uid!=null && uid>0 &&rechargeMoney!=null && rechargeMoney.compareTo(BigDecimal.ZERO)>0) {
            try{
                //检查uid是否有效
                User user=kuaiQianService.queryUser(uid);
                if(user!=null) {
                    //创建块钱支付接口需要的请求参数
                    Map<String,String> data=kuaiQianService.generateFormDate(uid,rechargeMoney,user.getPhone());
                    model.addAllAttributes(data);

                    String orderId=data.get("orderId");
                    String orderTime=data.get("orderTime");
                    //创建充值记录
                    kuaiQianService.addRecharge(uid,rechargeMoney,orderId);

                    //把订单号存放到redis
                    kuaiQianService.addOrderIdToRedis(orderId,orderTime);

                    //提交支付请求给form页面（thymeleaf）
                    view="kqForm";
                }
            }catch (Exception e) {
                e.printStackTrace();
            }
        }
        return view;
    }

    /*接收快钱给商家的支付结果,快钱以get方式发请求给商家*/
    @GetMapping("/rece/notify")
    @ResponseBody
    public String payResultNotify(HttpServletRequest request) {
        kuaiQianService.kqNotify(request);
        String payResult = request.getParameter("payResult");
        return "<result>1</result><redirecturl>http://localhost:8080/</redirecturl>";
    }

    /*从定时任务，调用的接口*/
    @GetMapping("/rece/query")
    @ResponseBody
    public String queryKQOrder(){
        kuaiQianService.handleQueryOrder();
        return "接收了查询请求";
    }
}
