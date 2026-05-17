package com.bjpowernode.front.view;

import com.bjpowernode.common.enums.RCode;

import java.sql.ResultSet;
import java.util.List;

/*统一的应答结果类,controller方法的返回值都是它*/
public class RespResult {
    //应答码，自定义的数字
    private int code;
    //code的文字说明,作提示给用户看
    private String msg;
    //单个数据
    private Object data;
    //集合数据
    private List list;
    //分页
    private PageInfo page;
    //访问token
    private String accessToken;

    //表示成功的RespResult对象
    public static RespResult ok(){
        RespResult res = new RespResult();
        res.setRCode(RCode.SUCC);
        return res;
    }
    //表示失败
    public static RespResult fail(){
        RespResult res = new RespResult();
        res.setRCode(RCode.UNKNOWN);
        return res;
    }

    public void setRCode(RCode rCode){
        this.code = rCode.getCode();
        this.msg =rCode.getText();
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public List getList() {
        return list;
    }

    public void setList(List list) {
        this.list = list;
    }

    public PageInfo getPage() {
        return page;
    }

    public void setPage(PageInfo page) {
        this.page = page;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}
