package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * 用户数据层接口
 */
@Mapper
public interface UserMapper {

    /**
     * 通过当前的openId获取用户信息
     * @param openid
     * @return
     */
    @Select("select * from user where openid=#{openId}")
    User selectUserInfoByOpenId(String openid);

    /**
     * 注册用户
     * @param user
     */
    void insert(User user);

//—————————————————————————工作台：计算新增用户数量——————————————————————————
    Integer countByMap(Map map);
}
