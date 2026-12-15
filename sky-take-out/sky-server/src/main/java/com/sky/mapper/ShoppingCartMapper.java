package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface ShoppingCartMapper {

    //通过用户Id查询用户购物车信息
    List<ShoppingCart> selectShoppingCartByUserId(ShoppingCart shoppingCart);

    //更新购物车
    void update(ShoppingCart shoppingCart);

     //购物车没东西就插入新东西到购物车中
    void insert(ShoppingCart shoppingCart);

    /**
     * 清空购物车
     * @param currentId
     */
    @Delete("delete  from shopping_cart where user_id=#{currentId}")
    void clear(Long currentId);

    /**
     * 删除当前用户的一条购物车信息
     * @param shoppingCart
     */
    @Delete("delete from shopping_cart where id=#{id}")
    void deleteShoppingCart(Long shoppingCart);
}
