package com.bjpowernode.api.pojo;

import com.bjpowernode.api.model.BidInfo;

public class InvestRecord extends BidInfo implements java.io.Serializable {
    private String productName;

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }
}
