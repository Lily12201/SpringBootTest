package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
@Mapper
public interface ShoppingCartMapper {
    //通过用户Id查询用户购物车信息
    List<ShoppingCart> selectShoppingCartByUserId(ShoppingCart shoppingCart);

    //更新购物车
    void update(ShoppingCart shoppingCart);

     //购物车没东西就插入新东西到购物车中
    void insert(ShoppingCart shoppingCart);
}
