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
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品管理
 */
@RestController
@RequestMapping("/admin/dish")
@Slf4j
@Api
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private DishMapper dishMapper;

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
     * 通过菜品id获取菜品信息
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
        return Result.success();
    }
    @DeleteMapping
    @ApiOperation("删除菜品信息")
    public Result deleteDish(@RequestParam List<Long>ids){
        log.info("当前需要删除的菜品ID: {}",ids.toString());
        dishService.deleteDishByDishId(ids);
        return Result.success();
    }
}
