package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.UserNotLoginException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务层接口实现类
 */
@Service
public class UserServiceImpl implements UserService {
    @Autowired
   private WeChatProperties weChatProperties;

    /**
     * 设置微信发送路径
     */
    private static final String WX_URL="https://api.weixin.qq.com/sns/jscode2session";
    @Autowired
    private UserMapper userMapper;

    /**
     * 微信登录
     * @param userLoginDTO
     * @return
     */
    @Override
    public User wxLogin(UserLoginDTO userLoginDTO) {
        //通过当前的code获取当前用户的openId
        //拼接数据

           Map<String, String> map = new HashMap<>();
           map.put("appid", weChatProperties.getAppid());
           map.put("secret", weChatProperties.getSecret());
           map.put("grant_type", "authorization_code");
           map.put("js_code", userLoginDTO.getCode());
           //向微信发送参数，获取openId
           String json = HttpClientUtil.doGet(WX_URL, map);
           //进行格式转化
           JSONObject jsonObject = JSONObject.parseObject(json);
           //获取openId
           String openid = jsonObject.getString("openid");


        //判断此openId在数据库中是否存在
        if(openid==null ){
            throw new UserNotLoginException(MessageConstant.LOGIN_FAILED);
        }

        //通过openId去查询这个用户信息
       User user= userMapper.selectUserInfoByOpenId(openid);
        //查完数据库之后判断
        if(user == null){
            //代表用户没有注册过
            //设置一个openid和createTimed把它放进去
            user=User.builder().openid(openid).createTime(LocalDateTime.now()).build();
            //注册用户
            userMapper.insert(user);
        }
        return user;
    }
}
