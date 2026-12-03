package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 菜品管理
 */
@Mapper
public interface DishMapper {
    //根据分类id查询菜品数量（分类管理中：根据id删除分类需要用）
    @Select("select count(id) from dish where category_id=#{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 1、新增菜品
     * @param dish
     */
    @AutoFill(value = OperationType.INSERT)
    void  addDish(Dish dish);

    /**
     * 1、根据菜名查询数据库；用于新增菜品中检验菜品是否唯一
     * @param dishName
     * @return
     */
    Dish getByName(String dishName);

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    Page<Dish> pageQuery(DishPageQueryDTO dishPageQueryDTO);
}
