package com.bjpowernode.front.controller;

import com.bjpowernode.api.model.RechargeRecord;
import com.bjpowernode.api.model.User;
import com.bjpowernode.api.pojo.InvestRecord;
import com.bjpowernode.common.constants.RedisKey;
import com.bjpowernode.common.util.CommonUtil;
import com.bjpowernode.front.view.invest.RankView;
import com.bjpowernode.front.view.RespResult;
import com.bjpowernode.front.view.invest.investResultView;
import com.bjpowernode.front.view.recharge.rechargeResultView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Tag(name="投资理财产品")
@RestController
@RequestMapping("/v1")
public class InvestController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(InvestController.class);

    /*投资排行榜*/
    @Operation(summary="投资排行榜",description = "显示投资金额最高的3位用户信息")
    @GetMapping("/invest/rank")
    public RespResult showInvestRank(){
        //从Redis查询数据
        Set<ZSetOperations.TypedTuple<String>> sets=
        stringRedisTemplate.boundZSetOps(RedisKey.KEY_INVEST_RANK)
                .reverseRangeWithScores(0,2);

        List<RankView> rankViews=new ArrayList<>();
        //遍历sets集合
        sets.forEach( tuple -> {

            rankViews.add(new RankView(CommonUtil.hidePhone(tuple.getValue()),tuple.getScore()));

        });

        RespResult respResult=RespResult.ok();
        respResult.setList(rankViews);
        return respResult;
    }

    /*查询用户的投资记录*/
    @Operation(summary = "查询用户投资记录")
    @GetMapping("/invest/records")
    public RespResult queryInvestRecordsByUid(@RequestHeader("uid") Integer uid,
                                              @RequestParam(required = false,defaultValue = "1") Integer pageNo,
                                              @RequestParam(required = false,defaultValue = "6") Integer pageSize){
        RespResult respResult=RespResult.fail();
        if(uid!=null && uid>0){
            int offset=(pageNo-1)*pageSize;
            List<InvestRecord> list=investService.queryInvestRecordListByUserId(uid,offset,pageSize);
            respResult=RespResult.ok();
            respResult.setList(this.toView(list));
        }
        return respResult;
    }

    private List<investResultView> toView(List<InvestRecord> src){
        List<investResultView> target=new ArrayList<investResultView>();
        src.forEach(record->{
            target.add(new investResultView(record));
        });
        return target;
    }

    /*购买理财产品，更新投资排行榜*/
    @PostMapping("/invest/product")
    @Operation(summary = "投资理财产品")
    public RespResult investProduct(@RequestParam("productId") Integer productId,
                                    @RequestParam("money") BigDecimal money,
                                    @RequestHeader("uid") Integer uid){
        RespResult respResult=RespResult.fail();
        if(uid!=null && uid>0 && productId!=null && productId>0
                && money!=null && money.intValue()%100==0 && money.intValue()>=100){
            int investResult=investService.investProduct(uid,productId,money);
            switch(investResult){
                case 1:
                    respResult=RespResult.ok();
                    modifyInvestRank(uid,money);
                    break;
                case 0:
                    respResult.setMsg("投资数据不正确");
                    break;
                case 2:
                    respResult.setMsg("资金账号不存在");
                    break;
                case 3:
                    respResult.setMsg("账户资金不足");
                    break;
                case 4:
                    respResult.setMsg("理财产品不存在");
                    break;
            }
        }
        return respResult;
    }

    private void modifyInvestRank(Integer uid,BigDecimal money){
        User user=userService.queryById(uid);
        if(user!=null){
            //更新redis中的投资排行榜
            stringRedisTemplate.boundZSetOps(RedisKey.KEY_INVEST_RANK)
                    .incrementScore(user.getPhone(),money.doubleValue());
        }
    }
}
