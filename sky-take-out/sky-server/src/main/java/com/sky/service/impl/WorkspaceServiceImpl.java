package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 工作台服务层实现类接口
 */
@Service
public class WorkspaceServiceImpl  implements WorkspaceService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetMealMapper setMealMapper;

    /**
     * 1、查询今日运营数据
     * @param begin
     * @param end
     * @return
     */
    @Override
    public BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end) {
        //用map装查询条件，HashMap真正存数据的容器，限制今天
        Map map = new HashMap();
        map.put("begin",begin);
        map.put("end",end);

        //1、查询一日内全部订单
    Integer totalOrderCount=orderMapper.countByMap(map);

        //2、今日已经完成的订单数量
        map.put("status", Orders.COMPLETED);
        Integer validOrderCount=orderMapper.countByMap(map);

        //3、今日营业额
        Double turnover=orderMapper.sumByMap(map);
        if(turnover==null){
            turnover=0.0;
        }

        //4、新增用户数量
        Integer newUsers=userMapper.countByMap(map);

        Double orderCompletionRate=0.0;
        Double unitPrice=0.0;
        //5、订单完成率=有效订单数/总订单数
        if(totalOrderCount!=0 && validOrderCount!=0){
            //完成率
            orderCompletionRate=validOrderCount.doubleValue()/totalOrderCount;
            //6、平均客单价=营业额/有效订单数
            unitPrice=turnover/validOrderCount;

        }
        //6、返回数据
        return BusinessDataVO.builder().turnover(turnover).validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate).unitPrice(unitPrice).newUsers(newUsers).build();
    }

    /**
     * 2、查询订单管理数据
     * @return
     */
    @Override
    public OrderOverViewVO getOrderOverView() {
        //根据订单管理中的数据类型，查询5中状态下的订单的数据
        Map map = new HashMap();
        //1、待接单 status=2
        map.put("status", Orders.TO_BE_CONFIRMED);
        Integer waitingOrders=orderMapper.countByMap(map);

        //2、待派送 status=3
        map.put("status",Orders.CONFIRMED);
        Integer deliveredOrders=orderMapper.countByMap(map);
        //3、已完成 status=5
        map.put("status",Orders.COMPLETED);
        Integer completedOrders=orderMapper.countByMap(map);

        //4、已取消 status=5
        map.put("status",Orders.CANCELLED);
        Integer cancelledOrders=orderMapper.countByMap(map);

        //5、全部订单
        map.remove("status");
        Integer allOrders=orderMapper.countByMap(map);

        return OrderOverViewVO.builder().waitingOrders(waitingOrders)
                .deliveredOrders(deliveredOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .allOrders(allOrders).build();
    }

    /**
     * 3、查询菜品总览
     * @return
     */
    @Override
    public DishOverViewVO getDishOverView() {
        //1、已启售
        Integer sold=dishMapper.countStatus(1);

        //2、已停售数量
        Integer discontinued=dishMapper.countStatus(0);

        //3、返回数据
        return DishOverViewVO.builder()
                .discontinued(discontinued)
                .sold(sold).build();
    }

    /**
     * 4、查询套餐总览
     * @return
     */
    @Override
    public SetmealOverViewVO getSetmealsOverView() {
        //1、已启售数量
        Integer sold=setMealMapper.countStatus(1);

        //2、已停售数量
        Integer discontinued=setMealMapper.countStatus(0);

        //3、返回数据
        return SetmealOverViewVO.builder()
                .sold(sold)
                .discontinued(discontinued).build();
    }


}
