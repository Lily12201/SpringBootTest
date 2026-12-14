package com.sky.controller.user;

import com.sky.entity.Setmeal;
import com.sky.result.Result;
import com.sky.service.SetMealService;
import com.sky.vo.DishItemVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端接口：套餐浏览接口
 */
@RestController("UserSetMealController")
@RequestMapping("/user/setmeal")
@Slf4j
public class SetMealController {
    @Autowired
    private SetMealService setMealService;

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    @GetMapping("list")
    @ApiOperation("根据分类id查询套餐")
    @Cacheable(cacheNames = "setMealCache",key="#categoryId")
    public Result<List<Setmeal>> List( @RequestParam Long categoryId){
        log.info("根据分类id查询套餐:{}",categoryId);
       List<Setmeal> list= setMealService.selectByCategoryId(categoryId);
        return Result.success(list);

    }

    /**
     * 根据套餐id查询包含的菜品
     * @param id
     * @return
     */
    @GetMapping("/dish/{id}")
    @ApiOperation("根据套餐id查询包含的菜品")
    public Result<List<DishItemVO>> getDishBySetmealId(@PathVariable Long id){
        log.info("根据套餐id查询包含的菜品:{}",id);
        List<DishItemVO> list=setMealService.getDishBySetmealId(id);
        return Result.success(list);
    }


}
