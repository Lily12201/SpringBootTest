package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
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
}
