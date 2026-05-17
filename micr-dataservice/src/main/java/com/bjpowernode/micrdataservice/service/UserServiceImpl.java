package com.bjpowernode.micrdataservice.service;

import com.bjpowernode.api.model.FinanceAccount;
import com.bjpowernode.api.model.User;
import com.bjpowernode.api.pojo.UserAccountInfo;
import com.bjpowernode.api.service.UserService;
import com.bjpowernode.common.util.CommonUtil;
import com.bjpowernode.micrdataservice.mapper.FinanceAccountMapper;
import com.bjpowernode.micrdataservice.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Date;


@DubboService(interfaceClass = UserService.class,version="1.0")
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private FinanceAccountMapper financeAccountMapper;

    @Value("${ylb.config.password-salt}")
    private String passwordsalt;


    @Override
    public User queryByPhone(String phone) {
        User user=null;
        user=userMapper.selectByPhone(phone);
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized int userRegister(String phone, String password) {
        int result=0;
        if(CommonUtil.checkPhone(phone)&&
                password!=null&&password.length()==32){
            //判断手机号在库中是否存在
            if(userMapper.selectByPhone(phone)==null){
                //注册密码的md5二次加密。给原始的密码加盐（salt）
                String newPassword = DigestUtils.md5DigestAsHex((password + passwordsalt).getBytes(StandardCharsets.UTF_8));
                //注册u_user
                User user=new User();
                user.setPhone(phone);
                user.setLoginPassword(newPassword);
                user.setAddTime(new Date());
                userMapper.insertReturnPrimaryKey(user);

                //获取主键user.getId()
                FinanceAccount financeAccount=new FinanceAccount();
                financeAccount.setUid(user.getId());
                financeAccount.setAvailableMoney(new BigDecimal(0));
                financeAccountMapper.insertSelective(financeAccount);
                //注册成功
                result=1;
            }else{
                //手机号存在
                result=2;
            }
        }
        return result;
    }

    @Override
    public User userLogin(String phone, String pWord) {
        User user=null;
        if(CommonUtil.checkPhone(phone)&&pWord!=null&&pWord.length()==32){
            //一定要指定编码方式。因为默认不是utf-8而前端计算使用的是utf-8.
            //默认密码aaa123
            String newPassWord=DigestUtils.md5DigestAsHex((pWord + passwordsalt).getBytes(StandardCharsets.UTF_8));
            System.out.println(newPassWord);
            user=userMapper.selectLogin(phone,newPassWord);
            if(user!=null){
                user.setLastLoginTime(new Date());
                userMapper.updateByPrimaryKeySelective(user);
            }
        }
        return user;
    }

    @Override
    public boolean modifyRealname(String phone, String name,String idCard) {
        int rows=0;
        if(!StringUtils.isAnyBlank(phone,name,idCard)){
            rows=userMapper.updateRealname(phone,name,idCard);
        }
        return rows>0;
    }

    @Override
    public UserAccountInfo queryUserAccountInfo(Integer uid) {
        UserAccountInfo userAccountInfo=null;
        if(uid!=null&&uid>0){
            userAccountInfo=userMapper.selectUserAccountById(uid);
        }
        return userAccountInfo;
    }

    @Override
    public User queryById(Integer uid) {
        User user=null;
        if(uid!=null&&uid>0){
            user=userMapper.selectByPrimaryKey(uid);
        }
        return user;
    }
}
