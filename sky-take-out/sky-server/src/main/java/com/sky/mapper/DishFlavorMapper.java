package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品口味接口
 */
@Mapper
public interface DishFlavorMapper {
    /**
     * 批量插入口味：一个菜好几个口味，所以一次插入减少循环
     * @param flavors
     */
    void addFlavorBatch(List<DishFlavor> flavors);

    /**
     * 通过dishId获取当前菜品的所有口味信息
     * @param dishId
     * @return
     */
    @Select("select * from dish_flavor where dish_id=#{id}")
    List<DishFlavor> selectFlavorByDishId(Long dishId);

    /**
     * 通过菜品ID删除所有的口味信息
     * @param dishId
     */
    @Delete("delete from dish_flavor where dish_id=#{id}")
    void deleteFlavorByDishId(Long dishId);

    /**
     * 用户端：根据菜品id集合批量查询口味
     * 因为分类查询出多个菜品
     * @param dishIds
     * @return
     */
    List<DishFlavor> selectFlavorByDishIds(List<Long> dishIds);
}
