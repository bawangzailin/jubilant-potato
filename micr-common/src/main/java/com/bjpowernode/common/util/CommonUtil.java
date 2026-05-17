package com.bjpowernode.common.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class CommonUtil {

    /*处理pageNo*/
    public static int defaultPageNo(Integer pageNo){
        int pNo=pageNo;
        if(pageNo==null||pageNo<1){
            pNo=1;
        }
        return pNo;
    }

    /*处理pageSize*/
    public static int defaultPageSize(Integer pageSize){
        int pSize=pageSize;
        if(pageSize==null||pageSize<1){
            pSize=1;
        }
        return pSize;
    }

    /*处理手机号*/
    public static String hidePhone(String phone){
        String res="***********";
        if(phone!=null && phone.trim().length()==11){
            res=phone.substring(0,3)+"******"+phone.substring(9,11); //substring包左不包右，相当于取了0,1,2,9,10
        }
        return res;
    }

    /*判断手机号是否合法*/
    public static boolean checkPhone(String phone){
        boolean res=false;
        if(phone!=null && phone.trim().length()==11){
            res =Pattern.matches("^1[1-9]\\d{9}$",phone);
        }
        return res;
    }

    /*比较BigDecimal数据,n1>=n2返回true*/
    public static boolean ge(BigDecimal n1,BigDecimal n2){
        if(n1==null||n2==null){
            throw new RuntimeException("参数为空");
        }else{
            return n1.compareTo(n2)>=0;
        }
    }
}
