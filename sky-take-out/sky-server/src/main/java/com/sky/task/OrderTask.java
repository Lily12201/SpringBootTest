package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

import static jdk.nashorn.internal.runtime.regexp.joni.Config.log;

/**
 * 自定义定时任务类
 */
@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;

    /**
     * 支付超时订单处理
     * 每分钟执行一次
     * 现在10点，time=9:45,订单9:40下的，还是待支付，查出来，改成已取消
     */
    @Scheduled(cron ="0 * * * * ?")
    public void processTimeoutOrder(){
       log.info("处理支付超时订单:{}", LocalDateTime.now());

       //1、当前时间往前推15分钟
        LocalDateTime time=LocalDateTime.now().plusMinutes(-15);
        //2、查询：待支付，并且下单时间早于time
        List<Orders> ordersList=orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT,time);

        //3、如果有数据
        if(ordersList !=null&&ordersList.size() > 0){
            ordersList.forEach(order->{
                order.setStatus(Orders.CANCELLED);
                order.setCancelReason("支付超时，自动取消");
                order.setCancelTime(LocalDateTime.now());
                orderMapper.update(order);
            });
        }
    }

    /**
     * 派送中订单处理
     * 每天凌晨1点执行一次
     * 凌晨1点执行，time=0点，前一天23点的派送订单，23：00<00:00;查出来，改成已完成
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void processDeliveryOrder(){
        log.info("处理派送中订单:{}", LocalDateTime.now());
        //1、当前时间往前推60分钟
        LocalDateTime time=LocalDateTime.now().plusMinutes(-60);
        //2、查询 派送中，并且下单时间早于time
        List<Orders> ordersList=orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS,time);
        //3、返回数据
        if(ordersList!=null&&ordersList.size()>0){
            ordersList.forEach(order->{
                order.setStatus(Orders.COMPLETED);
                orderMapper.update(order);
            });
        }
    }
}
