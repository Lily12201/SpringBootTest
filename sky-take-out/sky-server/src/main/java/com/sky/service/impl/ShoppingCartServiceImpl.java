package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.exception.DeletionNotAllowedException;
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
        shoppingCartMapper.clear(currentId);

    }

    /**
     * 通过ID删除购物车中的商品信息
     * @param shoppingCartDTO
     */
    @Override
    public void deleteShoppingCartById(ShoppingCartDTO shoppingCartDTO) {
        //1、属性拷贝，把前端的DTO和ID都封装一下
        ShoppingCart shoppingCart=new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());

        //2、根据登录用户ID查询购物车的信息
        List<ShoppingCart>shoppingCartList=shoppingCartMapper.selectShoppingCartByUserId(shoppingCart);

        //3、判断
        if(shoppingCartList!=null && shoppingCartList.size()>0){

            //（1）如果购物车商品数量>1，保留菜品或者套餐，在基础上-1
           if(shoppingCartList.get(0).getNumber()>1){
               shoppingCart=shoppingCartList.get(0);
               shoppingCart.setNumber(shoppingCart.getNumber()-1);
               shoppingCartMapper.update(shoppingCart);
           }else{
               //如果商品数量=1，则直接把整条数据删除
               shoppingCartMapper.deleteShoppingCart(shoppingCartList.get(0).getId());
           }
        }else{
            throw new DeletionNotAllowedException(MessageConstant.SHOPPING_CART_IS_NOT_DELETE);
        }


    }
}
