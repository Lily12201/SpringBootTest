package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 菜品口味接口
 */
@Mapper
public interface DishFlavorMapper {
    //批量插入口味：一个菜好几个口味，所以一次插入减少循环
    void addFlavorBatch(List<DishFlavor> flavors);
}
