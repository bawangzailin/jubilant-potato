package com.bjpowernode.api.pojo;

import java.io.Serializable;
import java.math.BigDecimal;

public class BaseInfo implements Serializable {
    /*历史平均利率*/
    private BigDecimal historyAvgRate;
    /*累计成交金额*/
    private BigDecimal sumBigMoney;
    /*注册人数*/
    private Integer registerUsers;

    public BaseInfo() {
    }

    public BaseInfo(BigDecimal historyAvgRate, BigDecimal sumBigMoney, Integer registerUsers) {
        this.historyAvgRate = historyAvgRate;
        this.sumBigMoney = sumBigMoney;
        this.registerUsers = registerUsers;
    }

    public BigDecimal getHistoryAvgRate() {
        return historyAvgRate;
    }

    public void setHistoryAvgRate(BigDecimal historyAvgRate) {
        this.historyAvgRate = historyAvgRate;
    }

    public BigDecimal getSumBigMoney() {
        return sumBigMoney;
    }

    public void setSumBigMoney(BigDecimal sumBigMoney) {
        this.sumBigMoney = sumBigMoney;
    }

    public Integer getRegisterUsers() {
        return registerUsers;
    }

    public void setRegisterUsers(Integer registerUsers) {
        this.registerUsers = registerUsers;
    }
}
