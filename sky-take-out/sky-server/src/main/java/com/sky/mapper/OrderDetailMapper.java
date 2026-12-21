package com.sky.mapper;

import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 订单详情数据层接口
 */
@Mapper
public interface OrderDetailMapper {

    /**
     * 批量插入订单详情数据:动态插入
     * @param orderDetailList
     */
    void insertBatch(List<OrderDetail> orderDetailList);

    /**
     * 根据订单id，查询订单详情
     * @param orderId
     * @return
     */
    List<OrderDetail> getByOrderId(Long orderId);
}
