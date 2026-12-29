package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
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
//——————————————————————————管理端：数据统计接口，用户统计接口————————————————————————

    /**
     * 1、查询新增用户
     * @param beginTime
     * @param endTime
     * @return
     */
    Integer countNewUser(@Param("beginTime") LocalDateTime beginTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 2、查询累加用户
     * @param endTime
     * @return
     */
    Integer countTotalUser(@Param("endTime") LocalDateTime endTime);
}
