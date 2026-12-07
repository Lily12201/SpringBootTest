package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.web.bind.annotation.RequestBody;

@Mapper
public interface SetMealMapper {
    //根据分类id查询套餐数量（分类管理中：根据id删除分类需要用）
    @Select("select count(id) from setmeal where category_id=#{category}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 1、新增套餐
     * @param setmeal
     */
    @AutoFill(OperationType.INSERT)
    void insertSetmeal(Setmeal setmeal);

    /**
     * 根据套餐名称查询
     * @param name
     * @return
     */
    @Select("select * from setmeal where name=#{name}")
    Setmeal getSetmealByName(String name);

    /**
     * 套餐分页查询
     * 查询的数据拷贝进SetmealVO,包装成Page<SetmaelVO>返回页面
     * @param setmealPageQueryDTO
     * @return
     */
    Page<SetmealVO> pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);
}
