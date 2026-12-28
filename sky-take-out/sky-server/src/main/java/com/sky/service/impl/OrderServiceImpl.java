package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.*;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.*;
import com.sky.websocket.WebSocketServer;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static jdk.nashorn.internal.runtime.regexp.joni.Config.log;

/**
 * 订单管理服务层实现类
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private WeChatPayUtil weChatPayUtil;
    @Autowired
    private WebSocketServer webSocketServer;

    /**
     * 1、用户下单
     * @param ordersSubmitDTO
     * @return
     */
    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        //1、校验地址是否为空，为空抛出异常不能下单
        //调用AddressBook去根据Id查询所有的地址（根据传过来的地址id去查询地址信息）
        AddressBook addressBook=addressBookMapper.getaddressById(ordersSubmitDTO.getAddressBookId());
        //判断返回报对象的数据
        if(addressBook==null){
            //抛出异常，用户地址为空，不能下单
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        //2、校验购物车是否为空，为空抛出异常不能下单
        //获取当前登录用户id，再通过登录用户查询当前用户的购物车
        Long userId= BaseContext.getCurrentId();
        //实例化购物车对象
        ShoppingCart shoppingCart=new ShoppingCart();
        //设置用户Id
        shoppingCart.setUserId(userId);
        //查询购物车信息
       List<ShoppingCart> shoppingCartList=shoppingCartMapper.selectShoppingCartByUserId(shoppingCart);
       //判断是否为空，为空抛出异常，不能下单
        if(shoppingCartList==null||shoppingCartList.isEmpty()){
            throw new AddressBookBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        //3、插入订单
        //实例化订单
        Orders orders=new Orders();
        //属性拷贝
        BeanUtils.copyProperties(ordersSubmitDTO,orders);
        //插入订单需要的参数
        //插入订单时间（订单生成时间/修改时间）
        orders.setOrderTime(LocalDateTime.now());
        //插入支付状态（未支付）
        orders.setPayStatus(Orders.UN_PAID);
        //插入订单状态（待付款）
        orders.setStatus(Orders.PENDING_PAYMENT);
        //插入订单号（通过java自带时间设置，类型转化为String ）
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        //插入手机号
        orders.setPhone(addressBook.getPhone());
        //插入收货人
        orders.setConsignee(addressBook.getConsignee());
        //插入用户id
        orders.setUserId(userId);
        //插入详细地址信息
        orders.setAddress(addressBook.getDetail());
        //插入订单，并且数据回显
        orderMapper.insert(orders);
        //4、插入订单明细
        //批量插入订单明细
        //创建list集合
        List<OrderDetail>  orderDetailList=new ArrayList<>();
        //for循环
        for(ShoppingCart cart:shoppingCartList){
            OrderDetail orderDetail=new OrderDetail();
            //设置订单详情ID（从新增订单数据中回显ID）
            orderDetail.setOrderId(orders.getId());
            //属性拷贝
            BeanUtils.copyProperties(cart,orderDetail);
            //将设置好的订单对象放入集合中
            orderDetailList.add(orderDetail);

        }
        //批量插入订单详情
        orderDetailMapper.insertBatch(orderDetailList);

        //5、清空购物车
        shoppingCartMapper.clear(userId);
        //6、封装返回数据
        //创建放回数组
        OrderSubmitVO orderSubmitVO=new OrderSubmitVO();
        //返回组装数据
        //下单时间
        orderSubmitVO.setOrderTime(orders.getOrderTime());
        //订单总金额
        orderSubmitVO.setOrderAmount(orders.getAmount());
        //订单号
        orderSubmitVO.setOrderNumber(orders.getNumber());
        //订单id
        orderSubmitVO.setId(orders.getId());
        //返回组装数据
        return orderSubmitVO;
    }

    /**
     * 2、用户支付
     * @param ordersPaymentDTO
     * @return
     */
    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) {
        //1、假设微信支付成功了，原本需要上架的Id号返回值的，不然不能支付

        //2、更新订单状态
        Orders orders=new Orders();
        //待接单
        orders.setStatus(Orders.TO_BE_CONFIRMED);
        //已支付
        orders.setPayStatus(Orders.PAID);
        //设置修改时间
        orders.setOrderTime(LocalDateTime.now());

        //3、根据订单号查询订单
        Orders ordersDB=orderMapper.getByNumber(ordersPaymentDTO.getOrderNumber());

        //4、判断是否存在次订单，不存在抛出异常
        if(ordersDB==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //5、订单存在，设置订单id
        orders.setId(ordersDB.getId());
        //6、更新订单：订单改成了待接单+已支付
        orderMapper.update(orders);
        //WebSocket：推送来单提醒
        Map map=new HashMap();
        //来单提醒
        map.put("type",1);
        map.put("orderId",ordersDB.getId());
        map.put("content","订单号："+ordersPaymentDTO.getOrderNumber());
        System.out.println("准备推送来单提醒");
        System.out.println(JSON.toJSONString(map));
        //发给在线管理端
        webSocketServer.sendToAllClient(JSON.toJSONString(map));
        System.out.println("推送代码执行完毕");

        //7、组合返回数据
        OrderPaymentVO orderPaymentVO=new OrderPaymentVO();
        //设置已经付款
        orderPaymentVO.setPackageStr(String.valueOf(Orders.PAID));
        return orderPaymentVO;
    }

    /**
     * 根据订单id查询订单详情
     * @param id
     * @return
     */
    @Override
    public OrderVO getOrderDetailById(Long id) {
        //1、直接调用数据层查询订单详情
        Orders orders=orderMapper.getById(id);

        //2、查询后判断是否为空，为空，抛出异常
        if(orders==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //3、这里做个限定，只能查的登录人自己的，不能查别人的
        if(!orders.getUserId().equals(BaseContext.getCurrentId())){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //4、根据回显的订单id，查询订单明细
        List<OrderDetail> orderDetailList=orderDetailMapper.getByOrderId(id);

        //5、组装返回数据OrderVO
        OrderVO orderVO=new OrderVO();
        BeanUtils.copyProperties(orders,orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    /**
     * 4、根据订单id取消订单
     * @param id
     */
    @Override
    public void cancelById(Long id) {
        //1、先根据id查询订单
        Orders orders=orderMapper.getById(id);
        if(orders==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //2、校验：是不是当前登录用户自己的订单
        if(!orders.getUserId().equals(BaseContext.getCurrentId())){
            throw new OrderBusinessException(MessageConstant.OTHERS_ORDER_NOTCANCEL);
        }
        //3、判断订单的状态：是不是已经支付且未接单
        Integer status=orders.getStatus();
        if(Orders.TO_BE_CONFIRMED.equals(status)){
            //待接单，微信退款+更新订单
            //原本真实项目中，这部分要调用后台系统生成的订单编号（商户订单），去真实退款
            //微信那边也有自己的transactionId（微信支付单号），微信生成的，退款的时候，微信退款接口需要传入这个商户订单号，用来定位这笔支付记录
            //但是，目前本地模拟，不需要真实调用微信退款，这时业务上表示“退款成功”
            //（1）更新订单状态
            orders.setStatus(Orders.CANCELLED);
            //（2）取消原因
            orders.setCancelReason("用户主动取消");
            //（3）取消时间
            orders.setCancelTime(LocalDateTime.now());
            //(4)调用更新订单后的数据
            orderMapper.update(orders);
        }else if(Orders.CONFIRMED.equals(status)||Orders.DELIVERY_IN_PROGRESS.equals(status)){
            throw new OrderBusinessException(MessageConstant.ORDERS_ACCEPT);
        } else if (Orders.CANCELLED.equals(status)) {
            throw new OrderBusinessException(MessageConstant.ORDERS_CANCELED);
        }else if(Orders.COMPLETED.equals(status)){
            throw new OrderBusinessException(MessageConstant.ORDERS_COMPLETED);
        }else{
            throw new OrderBusinessException(MessageConstant.NOW_ORDERS_NOTCANCEL);
        }

    }

    /**
     * 5、历史订单查询
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(OrdersPageQueryDTO ordersPageQueryDTO) {
        //1、获取当前登录用户id放入OTO中，以登录用户为准，防止全段篡改越权
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());

        //2、分页，使用PageHelper的方法
        PageHelper.startPage(ordersPageQueryDTO.getPage(),ordersPageQueryDTO.getPageSize());
        Page<Orders>pageData=orderMapper.pageQuery(ordersPageQueryDTO);
        //3、创建返回的集合OrderVO,用来放存放组装好的OrderVO,把orderDetailList数据属性拷贝到其中
        //循环遍历分页查询查到每一条Orders数据
        List<OrderVO> orderVOList=new ArrayList<>();
        for(Orders orders:pageData){
            //创建OrderVO对象，VO用来封装订单基础信息+订单详情列表
            OrderVO orderVO=new OrderVO();
            BeanUtils.copyProperties(orders,orderVO);
            //根据当前的订单id，查询对应的订单明细，存放入VO的明细集合
            orderVO.setOrderDetailList(orderDetailMapper.getByOrderId(orders.getId()));
            //把组装好的VO添加到结果集合
            orderVOList.add(orderVO);
        }
        //封装踪迹了数和VO数，返回分页结果
        return new PageResult(pageData.getTotal(),orderVOList);
    }

    /**
     * 6、再来一单
     * @param id
     * @return
     */
    @Override
    public void repeatOrder(Long id) {
        //1、根据id查询对应的旧订单，再来一单
        Orders oldOrders=orderMapper.getById(id);
        if(oldOrders==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //2、用户校验：登录用户只能操作自己的
        Long currentId=BaseContext.getCurrentId();
        if (!oldOrders.getUserId().equals(currentId)) {
            throw new OrderBusinessException(MessageConstant.NOT_OPERATE_ORDER);
        }
        //3、根据id查询订单明细
        List<OrderDetail> orderDetailList=orderDetailMapper.getByOrderId(id);
        if(orderDetailList==null||orderDetailList.isEmpty()){
            throw new OrderBusinessException(MessageConstant.NOT_FIND_DETAILORDER);
        }
        //4、把查到的旧订单菜品批量添加到购物车，返回成功，前端跳到下单页面，用户可以添加别的商品，选择新地址等，走submit下单
        //地址可以重新选择，先跳到下单页面，把商品列表回填到购物车，返回商品明细
        //地址可以由用户自己重新选
        //菜品：下架的商品/没有库存商品不能购买，还可以添加新的商品到购物车（商品下架/没库存已经在submitOrder中校验过了）
        //批量加入购物车
        for(OrderDetail order:orderDetailList){
            ShoppingCart cart=new ShoppingCart();
            BeanUtils.copyProperties(order,cart);
            cart.setUserId(BaseContext.getCurrentId());
            shoppingCartMapper.insert(cart);
        }

    }

    //——————————————————————————————以下是管理端：订单管理接口——————————————————————————


    @Override
    public PageResult pageSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        //1、利用PageHelper的方法分页查询
        PageHelper.startPage(ordersPageQueryDTO.getPage(),ordersPageQueryDTO.getPageSize());
        Page<Orders>pageData=orderMapper.pageQuerySearch(ordersPageQueryDTO);
        //2、调用数据层查询订单orders表：此时不用查详情，后面另写一个方法查询详情
        //根据返回数据里有orderDishes数值，所有要把OrderVO数据拷贝到Orders中
        List<OrderVO> orderVOList=new ArrayList<>();
        for(Orders orders:pageData){
            OrderVO orderVO=new OrderVO();
            BeanUtils.copyProperties(orders,orderVO);
            orderVOList.add(orderVO);
        }
        return new PageResult(pageData.getTotal(),orderVOList);
    }

    /**
     * 2、查询订单详情
     * @param id
     * @return
     */
    @Override
    public OrderVO orderDetail(Long id) {
        //1、根据id查询订单主表
        Orders orders=orderMapper.getById(id);
        //2、把订单基本信息复制到OrderVO
        OrderVO orderVO=new OrderVO();
        BeanUtils.copyProperties(orders,orderVO);

        //3、查询订单明细（循环展示每一道菜）
        List<OrderDetail> orderDetailList=orderDetailMapper.getByOrderId(id);
        //4、设置明细集合（详情页一行一行显示菜品）
        orderVO.setOrderDetailList(orderDetailList);
        //5、返回数据
        return orderVO;
    }

    /**
     * 3、各个状态的订单数量统计
     * @return
     */
    @Override
    public OrderStatisticsVO statistics() {
        //1、根据各个状态查询数据库
        //（1）待接单
        Integer toBeConfirmed=orderMapper.countStatus(Orders.TO_BE_CONFIRMED);
        //（2）待派送
        Integer confirmed=orderMapper.countStatus(Orders.CONFIRMED);
        //(3)派送中
        Integer deliveryInProgress=orderMapper.countStatus(Orders.DELIVERY_IN_PROGRESS);

        //2、查询后的数据返回一个集合到VO中返回前端
        OrderStatisticsVO orderStatisticsVO=new OrderStatisticsVO();
        orderStatisticsVO.setConfirmed(confirmed);
        orderStatisticsVO.setToBeConfirmed(toBeConfirmed);
        orderStatisticsVO.setDeliveryInProgress(deliveryInProgress);
        return orderStatisticsVO;
    }

    /**
     * 4、接单
     * @param ordersConfirmDTO
     */
    @Override
    public void confirm(OrdersConfirmDTO ordersConfirmDTO) {
        //1、查询订单
        Long id=ordersConfirmDTO.getId();
        Orders orders=orderMapper.getById(id);
        //2、校验订单：是否存在
        if(orders==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //3、判断是不是待接单
        if(!orders.getStatus().equals(Orders.TO_BE_CONFIRMED)){
            throw new OrderBusinessException(MessageConstant.NOT_CONFRIM);
        }
        //4、修改状态为已接单
        orders.setStatus(Orders.CONFIRMED);
        //5、更新
        orderMapper.update(orders);
    }

    /**
     * 5、拒单
     * @param ordersRejectionDTO
     */
    @Override
    @Transactional
    public void rejection(OrdersRejectionDTO ordersRejectionDTO) {
        //1、查询订单
        Long id=ordersRejectionDTO.getId();
        Orders orders=orderMapper.getById(id);
        //2、判断订单
        if(orders==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //3、判断状态:只有待接单状态才能拒单
        if(!orders.getStatus().equals(Orders.TO_BE_CONFIRMED)){
            throw new OrderBusinessException(MessageConstant.NOT_CONFRIM);
        }

        //4、修改订单
        orders.setStatus(Orders.CANCELLED);
        orders.setRejectionReason(ordersRejectionDTO.getRejectionReason());
        orders.setCancelTime(LocalDateTime.now());

        //5、更新
        orderMapper.update(orders);
    }

    /**
     * 6、取消订单
     * @param ordersCancelDTO
     */
    @Override
    public void cancel(OrdersCancelDTO ordersCancelDTO) {
        //1、获取订单
        Long id=ordersCancelDTO.getId();
        Orders orders=orderMapper.getById(id);
        //2、校验订单
        if(orders==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        //3、按照待付款、待派送、派送中、已完成状态可以取消订单
        if(!orders.getStatus().equals(Orders.PENDING_PAYMENT)&&
        !orders.getStatus().equals(Orders.CONFIRMED)&&
        !orders.getStatus().equals(Orders.DELIVERY_IN_PROGRESS)&&
        !orders.getStatus().equals(Orders.COMPLETED)){
            throw new OrderBusinessException(MessageConstant.NOT_CANCEL);
        }

        //4、本地模拟退款
        if(orders.getStatus().equals(Orders.PAID)){
            //模拟退款成功
            orders.setStatus(Orders.REFUND);
        }
        //5、修改订单
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelTime(LocalDateTime.now());
        orders.setCancelReason(ordersCancelDTO.getCancelReason());

        orderMapper.update(orders);

    }

    /**
     * 7、派送订单
     * @param id
     */
    @Override
    public void delivery(Long id) {
        //1、根据id查询订单
        Orders orders=orderMapper.getById(id);
        //2、判断订单是否存在
        if(orders==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //3、判断当前订单状态：必须是已经接单（待派送）
        if(!orders.getStatus().equals(Orders.CONFIRMED)){
            throw new OrderBusinessException(MessageConstant.NOT_DELIvERY);
        }
        //4、修改为派送中
        orders.setStatus(Orders.DELIVERY_IN_PROGRESS);
        //5、更新订单
        orderMapper.update(orders);
    }

    /**
     * 8、完成订单
     * @param id
     */
    @Override
    public void complete(Long id) {
        //1、查询订单
        Orders orders=orderMapper.getById(id);
        //校验是否有订单
        if(orders==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //3、校验订单状态，必须为配送中
        if(!orders.getStatus().equals(Orders.DELIVERY_IN_PROGRESS)){
            throw new OrderBusinessException(MessageConstant.NOT_COMPLETE);
        }
        //4、修改为已完成
        orders.setStatus(Orders.COMPLETED);
        //5、设置完成时间-即送达时间
        orders.setDeliveryTime(LocalDateTime.now());
        //6、更新订单
        orderMapper.update(orders);
    }

    /**
     * 用户订单管理接口：用户催单
     * @param id
     */
    @Override
    public void reminder(Long id) {
        //查订单是否存在
        Orders orders=orderMapper.getById(id);
        if(orders==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        //基于WebSocket实现催单
        Map map=new HashMap();
        //2代表用户催单
        map.put("type",2);
        map.put("orderId",id);
        map.put("content","订单号"+orders.getNumber());
        webSocketServer.sendToAllClient(JSON.toJSONString(map));
    }


}
