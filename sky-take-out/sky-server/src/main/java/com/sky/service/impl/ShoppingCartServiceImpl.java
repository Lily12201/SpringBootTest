package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 头购物车服务层实现类
 */
@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetMealMapper setmealMapper;
    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    @Override
    public void addSshoppingCart(ShoppingCartDTO shoppingCartDTO) {

        //1、获取当前用户信息
        Long userId= BaseContext.getCurrentId();

        //2、获取当前用户购物车信息:把DTO和userId都放入shoppingCart中
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartList=shoppingCartMapper.selectShoppingCartByUserId(shoppingCart);
        //3、判断当前传递的商品是否存在于购物车（只要查出来的数据不为空，就表示此商品或此套餐已经存在于购物车中）
        if(shoppingCartList !=null && shoppingCartList.size()>0){
            //限定查询结果一条
            shoppingCart=shoppingCartList.get(0);
            //在查到的数量上+1
            shoppingCart.setNumber(shoppingCart.getNumber()+1);
            //按主键更新：只更新数量
            shoppingCartMapper.update(shoppingCart);
            //更新用户信息
        }else{
            //不存在
            if(shoppingCartDTO.getDishId()!=null){
                //将菜品信息加入购物车
                Dish dish=dishMapper.selectByDishId(shoppingCartDTO.getDishId());
                shoppingCart.setName(dish.getName());
                shoppingCart.setImage(dish.getImage());
                shoppingCart.setAmount(dish.getPrice());
                shoppingCart.setNumber(1);
                shoppingCart.setCreateTime(LocalDateTime.now());
            }else{
                //将套餐信息添加到购物车
                Setmeal setmeal=setmealMapper.getSetmealById(shoppingCartDTO.getSetmealId());
                shoppingCart.setName(setmeal.getName());
                shoppingCart.setImage(setmeal.getImage());
                shoppingCart.setAmount(setmeal.getPrice());
                shoppingCart.setNumber(1);
                shoppingCart.setCreateTime(LocalDateTime.now());
            }
            shoppingCartMapper.insert(shoppingCart);
        }


    }

    /**
     * 查看购物车
     * @return
     */
    @Override
    public List<ShoppingCart> showShoppingCart() {
        ShoppingCart  shoppingCart=new ShoppingCart();
        shoppingCart.setUserId(BaseContext.getCurrentId());
        List<ShoppingCart> shoppingCartList=shoppingCartMapper.selectShoppingCartByUserId(shoppingCart);
        return shoppingCartList;
    }

    /**
     * 清空购物车
     * @param currentId
     */
    @Override
    public void clearShoppingCart(Long currentId) {
        shoppingCartMapper.deleteByUserId(currentId);

    }
}
