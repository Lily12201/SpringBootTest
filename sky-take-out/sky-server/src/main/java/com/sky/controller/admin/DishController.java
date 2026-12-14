package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.mapper.DishMapper;
import com.sky.result.PageResult;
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
import java.util.Set;

/**
 * 菜品管理
 */
@RestController
@RequestMapping("/admin/dish")
@Slf4j
@Api("菜品相关接口")
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 新增菜品
     * @param dishDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增菜品")
    public Result<Void> addDish(@RequestBody DishDTO dishDTO){
        log.info("新增菜品:{}",dishDTO);
        dishService.addDishAndFlavor(dishDTO);

        String key="dish_"+dishDTO.getCategoryId();
        clearRedis(key);
        return Result.success();
    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("菜品分页查询")
    public Result<PageResult>page(DishPageQueryDTO dishPageQueryDTO){
        log.info("菜品分页查询:{}",dishPageQueryDTO);
        PageResult pageResult=dishService.pageQuery(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 通过菜品id获取菜品信息（获取菜品信息+口味信息）
     * 为了在“修改页码”回显数据，看到原来的数据后再修改
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("通过id获取菜品信息")
    public Result<DishVO> getDishByDishId(@PathVariable Long id){
        log.info("获取菜品的id: {}",id);
        DishVO dishvo=dishService.getDishByDishId(id);
        return Result.success(dishvo);
    }

    /**
     * 修改菜单
     * @param dishDTO
     * @return
     */
    @PutMapping
    @ApiOperation("修改菜品信息")
    public Result updateDish(@RequestBody DishDTO dishDTO){
        log.info("修改菜品后的信息: {}",dishDTO);
        dishService.updateDish(dishDTO);
        clearRedis("dish_*");
        return Result.success();
    }

    /**
     * 批量删除菜品
     * @param ids
     * @return
     */
    @DeleteMapping
    @ApiOperation("删除菜品信息")
    public Result deleteDish(@RequestParam List<Long>ids){
        log.info("当前需要删除的菜品ID: {}",ids.toString());
        dishService.deleteDishByDishId(ids);
        clearRedis("dish_*");
        return Result.success();
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<Dish>> list(Long categoryId){
        log.info("根据分类id查询菜品: {}",categoryId);
        List<Dish> dishList = dishService.listByCategoryId(categoryId);
        return Result.success(dishList);
    }
    /**
     * 菜品起售、停售
     * @param status 状态 1起售 0停售
     * @param id 菜品id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("菜品起售/停售")
    public Result enableOrDisable(@PathVariable Integer status, Long id){
        log.info("菜品起售、停售:id={},status={}", id,status);
        dishService.enableOrDisable(status,id);
        clearRedis("dish_*");
        return Result.success();
    }

    /**
     * 清理缓存REDIS
     * @param key
     */
    public void clearRedis(String key){
        Set keys= redisTemplate.keys(key);
        redisTemplate.delete(keys);
    }

}
