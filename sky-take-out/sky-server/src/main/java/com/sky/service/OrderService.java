package com.sky.service;

import com.sky.dto.*;
import com.sky.result.PageResult;
import com.sky.vo.*;

/**
 * 订单管理服务层接口
 */
public interface OrderService {

    /**
     * 1、用户下单
     * @param ordersSubmitDTO
     * @return
     */
    OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO);

    /**
     * 2、用户支付
     * @param ordersPaymentDTO
     * @return
     */
    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO);

    /**
     * 3、根据id查询订单详情
     * @param id
     * @return
     */
    OrderVO getOrderDetailById(Long id);

    /**
     * 4、根据id取消订单
     * @param id
     */
    void cancelById(Long id);

    /**
     * 5、历史订单查询
     * @param ordersPageQueryDTO
     * @return
     */
    PageResult pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 6、再来一单
     * @param id
     * @return
     */
    void repeatOrder(Long id);

    //——————————————————————————————————以下是管理端：接口管理额等方法————————————————————————————

    /**
     * 1、订单搜索
     * @param ordersPageQueryDTO
     * @return
     */
    PageResult pageSearch(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 2、查询订单详情
     * @param id
     * @return
     */
    OrderVO orderDetail(Long id);
    /**
     * 3、各个状态的订单数量统计
     * @return
     */
    OrderStatisticsVO statistics();

    /**
     * 4、接单
     * @param ordersConfirmDTO
     */
    void confirm(OrdersConfirmDTO ordersConfirmDTO);

    /**
     * 5、拒单
     * @param ordersRejectionDTO
     */
    void rejection(OrdersRejectionDTO ordersRejectionDTO);

    /**
     * 6、取消订单
     * @param ordersCancelDTO
     */
    void cancel(OrdersCancelDTO ordersCancelDTO);

    /**
     * 7、派送订单
     * @param id
     */
    void delivery(Long id);

    /**
     * 8、完成订单
     * @param id
     */
    void complete(Long id);

    /**
     * 用户订单管理接口：用户催单
     * @param id
     */
    void reminder(Long id);
}
