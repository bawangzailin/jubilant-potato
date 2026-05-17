package com.bjpowernode.front.controller;

import org.apache.commons.lang3.StringUtils;
import com.bjpowernode.api.model.User;
import com.bjpowernode.api.pojo.UserAccountInfo;
import com.bjpowernode.api.service.UserService;
import com.bjpowernode.common.enums.RCode;
import com.bjpowernode.common.util.CommonUtil;
import com.bjpowernode.common.util.JwtUtil;
import com.bjpowernode.front.service.SmsService;
import com.bjpowernode.front.service.impl.RealnameServiceImpl;
import com.bjpowernode.front.view.RespResult;
import com.bjpowernode.front.vo.RealnameVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Tag(name="用户功能")
@RestController
@RequestMapping("/v1/user")
public class UserController extends BaseController {

    @Resource(name="smsCodeRegisterImpl")
    private SmsService smsRegisterService;
    @Resource(name="smsCodeLoginImpl")
    private SmsService smsLoginService;
    @Resource
    private RealnameServiceImpl realnameService;
    @Resource
    private JwtUtil jwtUtil;

    /*手机号注册用户*/
    @Operation(summary = "手机号注册用户")
    @PostMapping("/register")
    public RespResult userRegister(@RequestParam String phone,
                                   @RequestParam String pWord,
                                   @RequestParam String sCode){
        RespResult result = RespResult.fail();
        //检查手机号格式
        if(CommonUtil.checkPhone(phone)){
            //检查密码
            if(pWord!=null&&pWord.length()==32){
                if(sCode!=null&& smsRegisterService.checkSms(phone,sCode)){
                    //可以注册
                    int RegisterResult=userService.userRegister(phone,pWord);
                    if(RegisterResult==1){
                        result= RespResult.ok();
                    }else if(RegisterResult==2){
                        result.setRCode(RCode.PHONE_EXISTS_ERROR);
                    }else{
                        result.setRCode(RCode.REQUEST_PARAM_ERROR);
                    }
                }else{
                    //验证码无效
                    result.setRCode(RCode.SMS_CODE_INVALID);
                }
            }else{
                result.setRCode(RCode.REQUEST_PARAM_ERROR);
            }
        }else{
            result.setRCode(RCode.PHONE_FORMAT_ERROR);
        }
        return result;
    }

    /*判断手机号是否存在*/
    @Operation(summary = "判断手机号是否注册过")
    @GetMapping("/phone/exists")
    public RespResult phoneExists(@RequestParam("phone")
                                      @Parameter(name="phone",description = "手机号")
                                      String phone){
        RespResult result = new RespResult();
        result.setRCode(RCode.PHONE_EXISTS_ERROR);
        stringRedisTemplate.expire("user_phone_list",5, TimeUnit.MINUTES);

        /*检查手机号格式*/
        if(CommonUtil.checkPhone(phone)){
            User user = new User();
            if(stringRedisTemplate.opsForSet().isMember("user_phone_list", phone)){
                return result;
            }
            else{
                user = userService.queryByPhone(phone);
                if(user==null){
                    //可以注册
                    result=RespResult.ok();
                }else
                    stringRedisTemplate.opsForSet().add("user_phone_list", phone);
            }
        }else{
            result.setRCode(RCode.PHONE_FORMAT_ERROR);
        }

        return result;
    }

    /*登录，获取token-jwt*/
    @Operation(summary = "用户登录，获取访问token")
    @PostMapping("/login")
    public RespResult userLogin(@RequestParam String phone,
                                @RequestParam String pWord,
                                @RequestParam String sCode) throws Exception {
        RespResult result = RespResult.fail();
        if(CommonUtil.checkPhone(phone)&&pWord!=null&&pWord.length()==32){
            if(smsLoginService.checkSms(phone,sCode)){
                User user=userService.userLogin(phone,pWord);
                if(user!=null){
                    //登陆成功，生成对应token
                    Map<String,Object> data=new HashMap<>();
                    data.put("uid",user.getId());
                    String jwt=jwtUtil.CreateJwt(data,120);

                    result=RespResult.ok();
                    result.setAccessToken(jwt);

                    Map<String,Object> userInfo=new HashMap<>();
                    userInfo.put("uid",user.getId());
                    userInfo.put("name",user.getName());
                    userInfo.put("phone",user.getPhone());
                    result.setData(userInfo);
                }else{
                    result.setRCode(RCode.PHONE_LOGIN_PASSWORD_INVALID);
                }
            }else{
                result.setRCode(RCode.SMS_CODE_INVALID);
            }
        }else{
            result.setRCode(RCode.REQUEST_PARAM_ERROR);
        }
        return result;
    }


    /*实名认证 vo:value object*/
    @Operation(summary = "实名认证",description = "提供手机号，姓名，身份证号。认证姓名和身份证号是否一致")
    @PostMapping("/realname")
    public RespResult userRealname(@RequestBody RealnameVO realnameVO){
        RespResult result = RespResult.fail();
        //验证请求参数(没写验证码)
        if(CommonUtil.checkPhone(realnameVO.getPhone())){
            if(StringUtils.isNotBlank(realnameVO.getName()) && StringUtils.isNotBlank(realnameVO.getIdCard())) {
                //如果已经认证过了，就不用再做了
                User user = userService.queryByPhone(realnameVO.getPhone());
                if (user != null) {
                    if (StringUtils.isNotBlank(user.getName()) && StringUtils.isNotBlank(user.getIdCard())) {
                        result.setRCode(RCode.HAS_VERIFIED);
                    } else {
                        //调用第三方接口，判断认证结果
                        if (realnameService.handleRealname(realnameVO.getPhone(), realnameVO.getName(), realnameVO.getIdCard())) {
                            result = RespResult.ok();
                        } else {
                            result.setRCode(RCode.REALNAME_FAILED);
                        }
                    }
                }else{
                    result.setRCode(RCode.HAS_NOT_REGISTERED);
                }
            }
        }
        return result;
    }

    /*用户中心*/
    @Operation(summary="用户中心",description = "获取用户中心的用户信息")
    @GetMapping("/usercenter")
    public RespResult userCenter(@RequestHeader("uid") Integer uid){
        RespResult result = RespResult.fail();
        if(uid!=null&&uid>0){
            UserAccountInfo userAccountInfo= userService.queryUserAccountInfo(uid);
            if(userAccountInfo!=null){
                result=RespResult.ok();
                Map<String,Object> data=new HashMap<>();
                data.put("name",userAccountInfo.getName());
                data.put("phone",userAccountInfo.getPhone());
                data.put("headerUrl",userAccountInfo.getHeaderImage());
                if(userAccountInfo.getLastLoginTime()!=null){
                    data.put("lastLoginTime", DateFormatUtils.format(
                            userAccountInfo.getLastLoginTime(),"yyyy-MM-dd HH:mm:ss"));
                }else{
                    data.put("lastLoginTime",null);
                }

                data.put("availableMoney",userAccountInfo.getAvailableMoney());
                result.setData(data);
            }
        }
        return result;
    }


}
