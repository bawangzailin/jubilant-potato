package com.bjpowernode;

import org.apache.commons.lang3.time.DateUtils;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

public class MyTest {

    @Test
    public void test01() {
        Date cur = new Date();
        System.out.println("cur="+cur);

        //开始 14: 00:00:00
        Date date = DateUtils.addDays(cur, -1);
        System.out.println("date="+date);
        //需要00:00:00
        Date truncate=DateUtils.truncate(date, Calendar.DATE); //还可以是Calendar.MONTH,Calendar.HOURS
        System.out.println("truncate="+truncate);

        Date end = DateUtils.truncate(cur, Calendar.DATE);
        System.out.println("end="+end);
    }
}
