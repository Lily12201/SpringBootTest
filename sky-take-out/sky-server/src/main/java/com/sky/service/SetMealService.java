package com.sky.service;

import com.sky.dto.SetmealDTO;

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
}
