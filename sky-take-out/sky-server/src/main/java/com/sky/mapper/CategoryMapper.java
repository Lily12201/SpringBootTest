package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import org.apache.ibatis.annotations.*;
import org.aspectj.weaver.patterns.TypeCategoryTypePattern;

import java.util.List;

@Mapper
public interface CategoryMapper {
    /**
     * 根据名称查询（避免新增的n分类名称ame重复了）
     * @param name
     * @return
     */
    @Select("select * from category where name=#{name}")
    Category getByName(String name);
    /**
     * 新增分类
     * @param category
     */
    @Insert("insert into category" +
            "(type, name, sort, status, create_time, update_time, create_user, update_user) " +
            "values (#{type},#{name},#{sort},#{status},#{createTime},#{updateTime},#{createUser},#{updateUser})")
    void addCategory(Category category);

    /**
     * 分类分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    Page<Category> pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 启用/禁用分类
     * @param id
     * @param status
     */
    void enableOrDisable(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 修改分类
     * @param category
     */
    void updateCategory(Category category);

    /**
     * 根据id删除分类
     * @param id
     */
    @Delete("delete from category where id=#{id}")
    void deleteById(Long id);

    /**
     * 根据类型查询分类
     * @param category
     * @return
     */
    List<Category> listTypeCategory(Category  category);
}
