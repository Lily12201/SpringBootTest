package com.sky.mapper;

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
}
