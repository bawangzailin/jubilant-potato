package com.bjpowernode.api.pojo;

public class BidInfoProduct implements java.io.Serializable {

    private Integer id;
    private String phone;
    private String bidTime;
    private String bidMoney;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBidTime() {
        return bidTime;
    }

    public void setBidTime(String bidTime) {
        this.bidTime = bidTime;
    }

    public String getBidMoney() {
        return bidMoney;
    }

    public void setBidMoney(String bidMoney) {
        this.bidMoney = bidMoney;
    }
}
