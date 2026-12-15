package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

import java.util.List;

/**
 * 购物车服务层接口
 */
public interface ShoppingCartService {
    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    void addSshoppingCart(ShoppingCartDTO shoppingCartDTO);

    /**
     * 查看购物车
     * @return
     */
    List<ShoppingCart> showShoppingCart();

    /**
     * 清空购物车：根据登录的用户id清空购物车
     */
    void clearShoppingCart(Long currentId);

    /**
     * 通过ID删除购物车中的商品信息
     * @param shoppingCartDTO
     */
    void deleteShoppingCartById(ShoppingCartDTO shoppingCartDTO);
}
