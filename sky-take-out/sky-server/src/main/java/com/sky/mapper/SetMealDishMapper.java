package com.sky.mapper;

import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 套餐数据层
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

}
