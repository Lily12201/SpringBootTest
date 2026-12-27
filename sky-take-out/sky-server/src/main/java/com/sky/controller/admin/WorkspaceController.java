package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 工作台接口
 */
@RestController
@RequestMapping("/admin/workspace")
@Api("工作台接口")
@Slf4j
public class WorkspaceController {
    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 1、查询今日运营数据
     * @return
     */
    @GetMapping("/businessData")
    @ApiOperation("查询今日运营数据")
    public Result<BusinessDataVO> businessDate(){
        LocalDate today = LocalDate.now();
        //开始时间：00：00：00
        LocalDateTime begin = LocalDateTime.of(today, LocalTime.MIN);
        //结束时间：23：59：59
        LocalDateTime end = LocalDateTime.of(today, LocalTime.MAX);
        log.info("查询浸提运营数据:{}~{}",begin,end);
        BusinessDataVO businessDataVO = workspaceService.getBusinessData(begin,end);
        return Result.success(businessDataVO);
    }

    /**
     * 2、查询订单管理数据
     * @return
     */
     @GetMapping("/overviewOrders")
     @ApiOperation("查询订单管理数据")
    public Result<OrderOverViewVO> overviewOrders(){
        log.info("查询订单管理数据");
        OrderOverViewVO orderOverViewVO=workspaceService.getOrderOverView();
        return Result.success(orderOverViewVO);
    }

    /**
     * 3、查询菜品总览
     * @return
     */
    @GetMapping("/overviewDishes")
    @ApiOperation("查询菜品总览")
    public Result<DishOverViewVO> overviewDishes(){
        log.info("查询菜品总览");
        DishOverViewVO dishOverViewVO=workspaceService.getDishOverView();
        return Result.success(dishOverViewVO);
    }

    /**
     * 4、查询套餐总览
     * @return
     */
    @GetMapping("/overviewSetmeals")
    @ApiOperation("查询套餐总览")
    public Result<SetmealOverViewVO> overviewSetmeals(){
        log.info("查询套餐总览");
        SetmealOverViewVO setmealOverViewVO=workspaceService.getSetmealsOverView();
        return Result.success(setmealOverViewVO);
    }
}
