package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SetmealMapper {
    //根据分类id查询套餐数量（分类管理中：根据id删除分类需要用）
    @Select("select count(id) from setmeal where category_id=#{category}")
    Integer countByCategoryId(Long categoryId);
}
