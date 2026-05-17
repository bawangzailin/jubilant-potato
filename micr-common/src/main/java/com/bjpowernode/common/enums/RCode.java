package com.bjpowernode.common.enums;

public enum RCode {

    UNKNOWN(0,"请稍后重试"),
    SUCC(1000,"请求成功"),
    REQUEST_PARAM_ERROR(1001,"请求参数有误"),
    REQUEST_PRODUCT_TYPE_ERROR(1002,"产品类型有误"),
    PRODUCT_OFFLINE_ERROR(1003,"产品已经下线"),
    PHONE_FORMAT_ERROR(1004,"手机号格式错误"),
    PHONE_EXISTS_ERROR(1005,"手机号已被注册"),
    SMS_CODE_CAN_USE(1006,"验证码可以继续使用"),
    SMS_CODE_INVALID(1007,"验证码无效"),
    PHONE_LOGIN_PASSWORD_INVALID(1008,"手机号或密码错误"),
    REALNAME_FAILED(1009,"实名认证失败"),
    HAS_VERIFIED(1010,"已经实名认证过了"),
    HAS_NOT_REGISTERED(1011,"手机号还未注册"),



    TOKEN_INVALID(3000,"访问token无效"),
    ;

    RCode(int c, String t){
        this.code = c;
        this.text = t;
    }

    /*应答码
     * 0代表默认
     * 1000-2000是请求参数错误
     * 2000-3000是服务器请求错误
     * 3000-4000是访问dubbo的应答结果
     * */
    private int code;
    private String text;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
