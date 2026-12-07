package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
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
}
