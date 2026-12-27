package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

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
     * 2、菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 3、根据dishId获取菜品信息
     * @param dishId
     * @return
     */
    @Select("select * from dish where id=#{id}")
    Dish selectByDishId(Long dishId);

    /**
     * 4、修改菜品信息
     * @param dish
     */
    @AutoFill(OperationType.UPDATE)
    void updateDish(Dish dish);

    /**
     * 5、根据DishId删除菜品
     * @param id
     */
    @Delete("delete from dish where id=#{id}")
    void deleteByDishId(Long id);

    /**
     * 6、根据分类id查询菜品
     * @param categoryId
     * @return
     */
    List<Dish> selectByCategoryId(Long categoryId);

    /**
     * 7、菜品起售、停售
     * @param id
     * @param status
     */
    void enableOrDisable(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 根据分类查询菜品基础信息（关联分类表拿到分类名称）
     * @param categoryId
     * @return
     */
    List<DishVO> listDishesByCategoryId(Long categoryId);

    /**
     * 工作台：查询已经启售的菜品
     * @param i
     * @return
     */
    Integer countStatus(int i);
}
