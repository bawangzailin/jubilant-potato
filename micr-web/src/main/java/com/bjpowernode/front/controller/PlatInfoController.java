package com.bjpowernode.front.controller;

import com.bjpowernode.api.pojo.BaseInfo;
import com.bjpowernode.front.view.RespResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name="平台信息功能")
@RestController
@RequestMapping("/v1")
public class PlatInfoController extends BaseController{


    /*平台基本信息*/
    @Operation(summary = "平台三项基本信息",description = "注册人数，平均的利率，总投资金额")
    @GetMapping("/plat/info")
    public RespResult queryPlatBaseInfo(){
        BaseInfo baseInfo = platBaseInfoService.queryPlatBaseInfo(); //子承父业

        RespResult result = new RespResult();
        result.setCode(1000);
        result.setMsg("查询平台信息成功");
        result.setData(baseInfo);
        return result;
    }
}
