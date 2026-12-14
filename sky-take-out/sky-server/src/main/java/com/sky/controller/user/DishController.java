package com.sky.controller.user;

import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 根据分类id查询菜品
 */
@RestController("UserDishController")
@RequestMapping("/user/dish")
@Slf4j
@Api("C端：菜品浏览接口")
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<DishVO>>getDishByCategoryId(@RequestParam Long categoryId){
        log.info("根据分类id查询菜品:{}",categoryId);
        //首先设置当前的储存名称，key-value，key是不允许重复的，dish_? ?代表分类的ID
        String key="dish_"+categoryId;
        //获取一下缓存中的数据
        List<DishVO> dishVOList=(List<DishVO>) redisTemplate.opsForValue().get(key);
        //判断集合数据是否存在，如果存在则直接返回数据，但是如果不存在则代表是第一次访问，将数据查询出来，再保存到缓存中
        if(dishVOList !=null && !dishVOList.isEmpty()){
            return Result.success(dishVOList);
        }
        //不存在
        //查询起售中的菜品
       Dish dish=new Dish();
        dish.setCategoryId(categoryId);
        dish.setStatus(StatusConstant.ENABLE);
        List<DishVO>list=dishService.getDishByCategoryId(categoryId);

        //储存到缓存中
        redisTemplate.opsForValue().set(key,list);
        //返回数据
        return Result.success(list);

    }
}
