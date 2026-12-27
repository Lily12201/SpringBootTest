package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 套餐基本信息数据层
 */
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
     * 根据套餐名称查询（用来判断新增名称的唯一性）
     * @param name
     * @return
     */
    @Select("select * from setmeal where name=#{name}")
    Setmeal getSetmealByName(String name);

    /**
     * 2、套餐分页查询
     * 查询的数据拷贝进SetmealVO,包装成Page<SetmaelVO>返回页面
     * @param setmealPageQueryDTO
     * @return
     */
    Page<SetmealVO> pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    /**
     * 3、根据套餐id查询基本套餐信息
     * 利用基本套餐数据实体类
     * @param id
     * @return
     */
    @Select("select * from setmeal where id=#{id}")
    Setmeal getSetmealById(Long id);

    /**
     * 4、修改套餐信息
     * @param setmeal
     */
    @AutoFill(OperationType.UPDATE)
    void updateSetmeal(Setmeal setmeal);

    /**
     * 根据setmealid删除套餐
     * @param id
     */
    @Delete("delete from setmeal where id=#{id}")
    void deleteSetmealById(Long id);

    /**
     * 套餐起售/停售
     * @param status
     * @param id
     */
    @Update("update setmeal set status=#{status} where id=#{id}")
    void enableOrDisable(Integer status, Long id);

    /**
     * 用户端：根据分类id查询套餐
     * @param categoryId
     * @return
     */
    @Select("select * from setmeal where category_id=#{catagoryId} and status=1")
    List<Setmeal> getSetmealByCategoryId(Long categoryId);

    /**
     * 根据套餐id获取菜品信息，套餐id=setmealId
     * @param setmealId
     * @return
     */
    List<DishItemVO> getDishBySetmealId(Long setmealId);

    /**
     * 工作台：查询套餐总览
     * @param i
     * @return
     */
    Integer countStatus(int i);
}
