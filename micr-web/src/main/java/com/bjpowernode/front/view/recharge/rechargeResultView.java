package com.bjpowernode.front.view.recharge;

import com.bjpowernode.api.model.RechargeRecord;
import org.apache.commons.lang3.time.DateFormatUtils;

import java.math.BigDecimal;

public class rechargeResultView {
    private Integer id;
    private String result;
    private String rechargeDate;
    private BigDecimal rechargeMoney;

    public rechargeResultView(RechargeRecord src) {
        this.id = src.getId();
        if(src.getRechargeTime() != null) {
            this.rechargeDate = DateFormatUtils.format(src.getRechargeTime(), "yyyy-MM-dd HH:mm:ss");
        }else{
            this.rechargeDate = "";
        }
        this.rechargeMoney = src.getRechargeMoney();
        switch(src.getRechargeStatus()) {
            case 0:
                this.result = "充值中";
                break;
            case 1:
                this.result = "充值成功";
                break;
            case 2:
                this.result = "充值失败";
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getRechargeDate() {
        return rechargeDate;
    }

    public void setRechargeDate(String rechargeDate) {
        this.rechargeDate = rechargeDate;
    }

    public BigDecimal getRechargeMoney() {
        return rechargeMoney;
    }

    public void setRechargeMoney(BigDecimal rechargeMoney) {
        this.rechargeMoney = rechargeMoney;
    }
}
