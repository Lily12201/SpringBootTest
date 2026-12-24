package com.sky.constant;

/**
 * 信息提示常量类
 */
public class MessageConstant {

    public static final String PASSWORD_ERROR = "密码错误";
    public static final String ACCOUNT_NOT_FOUND = "账号不存在";
    public static final String ACCOUNT_LOCKED = "账号被锁定";
    public static final String UNKNOWN_ERROR = "未知错误";
    public static final String USER_NOT_LOGIN = "用户未登录";
    public static final String CATEGORY_BE_RELATED_BY_SETMEAL = "当前分类关联了套餐,不能删除";
    public static final String CATEGORY_BE_RELATED_BY_DISH = "当前分类关联了菜品,不能删除";
    public static final String SHOPPING_CART_IS_NULL = "购物车数据为空，不能下单";
    public static final String ADDRESS_BOOK_IS_NULL = "用户地址为空，不能下单";
    public static final String SHOPPING_CART_IS_NOT_DELETE="购物车数据为空，不能删除！";
    public static final String LOGIN_FAILED = "登录失败";
    public static final String UPLOAD_FAILED = "文件上传失败";
    public static final String SETMEAL_ENABLE_FAILED = "套餐内包含未启售菜品，无法启售";
    public static final String PASSWORD_EDIT_FAILED = "密码修改失败";
    public static final String DISH_ON_SALE = "起售中的菜品不能删除";
    public static final String SETMEAL_ON_SALE = "起售中的套餐不能删除";
    public static final String DISH_BE_RELATED_BY_SETMEAL = "当前菜品关联了套餐,不能删除";
    public static final String ORDER_STATUS_ERROR = "订单状态错误";
    public static final String ORDER_NOT_FOUND = "订单不存在";
    //全局捕获异常中返回“新增员工”id异常信息
    public static final String EMPLOYEE_IS_NOTNULL="此ID已存在";
    //全局捕获一阿昌返回“新增分类：异常信息
    public static final String CATEGORY_IS_NOTNULL="此name分类名称已存在！";
    public static  final String DISHNAME_IS_NOTNULL="菜名name已经存在，请勿重复添加！";
    public static final String SETMEAL_IS_NOTNULL="套餐名称name已经存在，请勿重复添加！";
    public static final String DISHSTATUS_IS_FAILED="停售菜品不能加入套餐！";
    public static final String USERNAME_IS_USERD="用户名已经存在";
    public static final String OLDPASSWORD_ERROR="原始密码错误！";
    public static final String OTHERS_ORDER_NOTCANCEL="不能取消别人的订单";
    public static final String ORDERS_ACCEPT="订单已接单或派送中，请联系商家协商取消！";
    public static final String ORDERS_CANCELED="订单已取消";
    public static final String ORDERS_COMPLETED="订单已完成，请使用申请退款功能";
    public static final String NOW_ORDERS_NOTCANCEL="当前订单不支持取消";
    public static final String NOT_OPERATE_ORDER="无权操作此订单！";
    public static final String NOT_FIND_DETAILORDER="订单没有商品，无法再来一单！";
    public static final String NOT_CONFRIM="当前订单状态不能接单/拒单";
    public static final String NOT_CANCEL="当前订单不能取消";
    public static final String NOT_DELIvERY="当前订单不能派送！";
    public static final String NOT_COMPLETE="当前订单不能完成";
}
