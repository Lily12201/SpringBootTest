package com.sky.service;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

public interface DishService {

    /**
     * 新增菜品
     * @param dishDTO
     */
    void addDishAndFlavor(DishDTO dishDTO);

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 通过菜品id获取信息
     * @param id
     * @return
     */
    DishVO getDishByDishId(Long id);

    /**
     * 修改菜品信息
     * @param dishDTO
     */

    void updateDish(DishDTO dishDTO);

    /**
     * 通过传递的DishId集合批量删除菜品
     * @param ids
     */
    void deleteDishByDishId(List<Long> ids);

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    List<Dish> listByCategoryId(Long categoryId);

    /**
     * 菜品起售、停售
     * @param status
     * @param id
     */
    void enableOrDisable(Integer status, Long id);

    /**
     * 根据
     * @param categoryId
     * @return
     */
    List<DishVO> getDishByCategoryId(Long categoryId);
}
