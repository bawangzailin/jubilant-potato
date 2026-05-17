package com.bjpowernode.micrdataservice.mapper;

import com.bjpowernode.api.model.User;
import com.bjpowernode.api.pojo.UserAccountInfo;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.dubbo.remoting.http12.rest.Param;

public interface UserMapper {
    /*统计注册人数*/
    int selectCountUsers();
    /*根据手机号查询用户*/
    User selectByPhone(@Param("phone") String phone);
    /*添加记录，获取主键值*/
    int insertReturnPrimaryKey(User user);
    /*登录*/
    User selectLogin(@Param("phone") String phone,@Param("newPassword") String newPassword);
    /*更新实名认证信息*/
    int updateRealname(@Param("phone") String phone,@Param("name") String name,@Param("idCard") String idCard);
    /*查询用户中心的用户信息*/
    UserAccountInfo selectUserAccountById(@Param("uid") Integer uid);

    int deleteByPrimaryKey(Integer id);

    int insert(User record);

    int insertSelective(User record);

    User selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(User record);

    int updateByPrimaryKey(User record);

}