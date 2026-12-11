package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺营业状态
 */
@RestController("ShopUserController")
@Api("店铺操作接口")
@Slf4j
@RequestMapping("/user/shop/")
public class ShopController {

    //设置redis key常量
    public static final String KEY="SHOP_STATUS";

    @Autowired
    private RedisTemplate redisTemplate;


    /**
     * 2、获取营业状态
     * @return
     */
    @GetMapping("/{status}")
    @ApiOperation("获取营业状态")
    public Result<Integer> getStstus(){
        Integer status = (Integer) redisTemplate.opsForValue().get(KEY);
        if(status !=null){
            log.info("获取店铺的营业状态为: {}",status == 1? "营业中":"打样中");

        }
        return Result.success(status);
    }

}
