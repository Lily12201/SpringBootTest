package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;

import java.util.List;

/**
 * 套餐管理服务层接口
 */
public interface SetMealService {
    /**
     * 新增套餐
     *
     * @param setmealDTO
     */
    void addSetmealAndDish(SetmealDTO setmealDTO);

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    /**
     * 根据id查询套餐信息
     * 查询的数据封装到SetmealVO中返回到前端页面
     * @param id
     * @return
     */
    SetmealVO getSetMealById(Long id);

    /**
     * 修改套餐
     * 服务层是对前端DTO逻辑判断，后调用数据层mapper数据
     */
    void updateSetMeal(SetmealDTO setmealDTO);

    /**
     * 批量删除套餐
     * 通过传递的id批量删除菜单
     * @param ids
     */
    void deleteSetMealDish(List<Long> ids);

    /**
     * 套餐起售/停售
     * @param status
     * @param id
     */
    void enableOrDisable(Integer status, Long id);

    /**
     * 根据分类id查询套餐的基本信息（这一步可以先不查套餐里的菜品）
     * @param categoryId
     * @return
     */
    List<Setmeal> selectByCategoryId(Long categoryId);

    /**
     * 根据套餐id查询包含的菜品
     * @param setmealId
     * @return
     */
    List<DishItemVO> getDishBySetmealId(Long setmealId);
}
