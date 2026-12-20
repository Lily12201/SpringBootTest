package com.sky.mapper;

import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.vo.OrderSubmitVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 订单管理数据层接口
 */
@Mapper
public interface OrderMapper {

    /**
     * 插入/新增订单
     * 后面还u需要插入详细的订单，所以需要在xml中写插入订单，并需要数据回显id
     * @param orders
     */
    void insert(Orders orders);


}
