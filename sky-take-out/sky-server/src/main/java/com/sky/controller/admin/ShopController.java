package com.sky.controller.admin;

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
@RestController("ShopAdminController")
@Api("店铺操作接口")
@Slf4j
@RequestMapping("/admin/shop/")
public class ShopController {

    //设置redis key常量
    public static final String KEY="SHOP_STATUS";

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 1、设置营业状态
     * @param status
     * @return
     */
    @PutMapping("/{status}")
    @ApiOperation("设置营业状态")
    public Result setStatus(@PathVariable Integer status){
        log.info("设置营业状态: {}",status);
        redisTemplate.opsForValue().set(KEY,status);
        return Result.success();
    }

    /**
     * 2、获取营业状态
     * @return
     */
    @GetMapping("/{status}")
    @ApiOperation("获取营业状态")
    public Result<Integer> getStstus(){
        Integer status = (Integer) redisTemplate.opsForValue().get(KEY);
        if(status !=null){
            log.info("获取店铺的营业状态为: {}",status == 1? "营业执":"打样中");

        }
        return Result.success(status);
    }

}
