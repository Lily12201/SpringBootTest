package com.sky.mapper;

import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 套餐中菜品信息数据层
 */
@Mapper
public interface SetMealDishMapper {
    /**
     * 根据菜品id获取当前的套餐信息
     * @param id
     * @return
     */
    @Select("select * from setmeal_dish where dish_id=#{id}")
    List<Setmeal>selectSetMealByDishId(Long id);

    /**
     * 批量插入套餐中的菜品
     * @param setmealList
     */
    void addSetMealDishBatch(@Param("setmealList")List<SetmealDish> setmealList);

    /**
     * 根据套餐id查询包含的所有菜品信息
     * @param id
     * @return
     */
    @Select("select * from setmeal_dish where setmeal_id=#{id}")
    List<SetmealDish> selectSetMealDishById(@Param("id")Long id);

    /**
     * 根据套餐ssetmealId删除套餐中的菜品信息
     * @param setmealId
     */
    @Delete("delete from setmeal_dish where setmeal_id=#{id}")
    void deleteSetMealDishById(Long setmealId);


}
