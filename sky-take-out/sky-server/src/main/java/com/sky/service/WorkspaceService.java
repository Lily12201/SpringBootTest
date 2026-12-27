package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;

import java.time.LocalDateTime;

/**
 * 工作台服务层接口
 */
public interface WorkspaceService {
    /**
     * 1、查询今日运营数据
     * @param begin
     * @param end
     * @return
     */
    BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end);

    /**
     * 2、查询订单管理数据
     * @return
     */
    OrderOverViewVO getOrderOverView();

    /**
     * 3、查询菜品总览
     * @return
     */
    DishOverViewVO getDishOverView();

    /**
     * 4、查询套餐总览
     * @return
     */
    SetmealOverViewVO getSetmealsOverView();
}
