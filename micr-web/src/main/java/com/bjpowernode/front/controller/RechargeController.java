package com.bjpowernode.front.controller;

import com.bjpowernode.api.model.RechargeRecord;
import com.bjpowernode.common.util.CommonUtil;
import com.bjpowernode.front.view.RespResult;
import com.bjpowernode.front.view.recharge.rechargeResultView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Tag(name="充值业务")
@RestController
@RequestMapping("/v1")
public class RechargeController extends BaseController{

    /*查询充值流水*/
    @Operation(summary = "查询某个用户的充值记录")
    @GetMapping("/recharge/records")
    public RespResult queryRechargePage(@RequestHeader("uid") Integer uid,
                                        @RequestParam(required = false,defaultValue = "1") Integer pageNo,
                                        @RequestParam(required = false,defaultValue = "6") Integer pageSize){
        RespResult result=RespResult.fail();
        if(uid!=null && uid>0){
            int offset=(pageNo-1)*pageSize;
            List<RechargeRecord> records=rechargeService.queryByUid(uid,offset,pageSize);
            result=RespResult.ok();
            result.setList(this.toView(records));
            //没有做分页
        }
        return result;
    }

    private List<rechargeResultView> toView(List<RechargeRecord> src){
        List<rechargeResultView> target=new ArrayList<rechargeResultView>();
        src.forEach(record->{
            target.add(new rechargeResultView(record));
        });
        return target;
    }
}
