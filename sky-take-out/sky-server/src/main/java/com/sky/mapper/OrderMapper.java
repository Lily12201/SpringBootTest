package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.vo.OrderSubmitVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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

    /**
     * 2、根据订单号查询订单
     * @param orderNumber
     * @return
     */
    @Select("select * from orders where number=#{number}")
    Orders getByNumber(String orderNumber);

    /**
     * 3、更新订单数据
     * @param orders
     */
    void update(Orders orders);

    /**
     * 4、根据id查询订单
     * @param id
     * @return
     */
    @Select("select * from orders where id=#{id}")
    Orders getById(Long id);

    /**
     * 5、历史订单查询：分页查询
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    //——————————————————————————————————以下是管理端：订单接口管理——————————————————————

    /**
     * 1、订单搜索
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> pageQuerySearch(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 3、各个状态订单数量——待接单
     * @param status
     * @return
     */
    Integer countStatus(Integer status);
    //————————————————————————————————工作台接口：查询一天的订单数量————————————————————————

    /**
     * 1、今日订单总数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);

    /**
     * 2、今日总营业额
     * @param map
     * @return
     */
    Double sumByMap(Map map);


    //————————————————————————————订单状态定时处理（新方法 Spring task/cron表达式）————————————————————————————

    /**
     * 订单内状态定时处理
     * 返回一个集合，因为i符合条件的订单不止一个
     * @param status
     * @param orderTime
     * @return
     */
    @Select("select * from orders where status = #{status} and order_time <#{orderTime}")
    List<Orders> getByStatusAndOrderTimeLT(Integer status, LocalDateTime orderTime);

    //—————————————————————————————————管理端：数据统计接口————————————————————————————————————————

    /**
     * 1、营业额统计
     * @param beginTime
     * @param endTime
     * @return
     */
    Double sumTurnover(LocalDateTime beginTime, LocalDateTime endTime);

    /**
     * 3、订单统计：查询全部订单
     * @param beginTime
     * @param endTime
     * @return
     */
    Integer countOrder(@Param("beginTime") LocalDateTime beginTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 3、订单统计：查询有效订单
     * @param beginTime
     * @param endTime
     * @return
     */
    Integer countValidOrder(@Param("beginTime") LocalDateTime beginTime, @Param("endTime") LocalDateTime endTime);

    /**
     *4、销量排列top10接口
     * @param beginTime
     * @param endTime
     * @return
     */
    List<GoodsSalesDTO> getSalesTop10(LocalDateTime beginTime, LocalDateTime endTime);
}
