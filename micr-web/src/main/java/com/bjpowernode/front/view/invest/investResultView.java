package com.bjpowernode.front.view.invest;

import com.bjpowernode.api.pojo.InvestRecord;
import org.apache.commons.lang3.time.DateFormatUtils;

import java.math.BigDecimal;

public class investResultView {

    private Integer id;
    private String productName;
    private String InvestDate;
    private BigDecimal bidMoney;
    public investResultView(InvestRecord record) {
        this.id = record.getId();
        this.productName = record.getProductName();
        this.bidMoney = record.getBidMoney();
        if(record.getBidTime() != null) {
            this.InvestDate = DateFormatUtils.format(record.getBidTime(), "yyyy-MM-dd HH:mm:ss");
        }else{
            this.InvestDate = "";
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getInvestDate() {
        return InvestDate;
    }

    public void setInvestDate(String investDate) {
        InvestDate = investDate;
    }

    public BigDecimal getBidMoney() {
        return bidMoney;
    }

    public void setBidMoney(BigDecimal bidMoney) {
        this.bidMoney = bidMoney;
    }
}
