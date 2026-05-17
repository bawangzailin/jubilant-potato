package com.bjpowernode.front.view.invest;

import org.jspecify.annotations.Nullable;

public class RankView {
    private String phone;
    private Double money;

    public RankView(@Nullable String value, @Nullable Double score) {
        this.phone=value;
        this.money=score;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Double getMoney() {
        return money;
    }

    public void setMoney(Double money) {
        this.money = money;
    }
}
