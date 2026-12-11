package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealDishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetMealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 套餐管理服务层实现类
 */
@Service
public class SetMealServiceImpl implements SetMealService {


    @Autowired
    private SetMealMapper setMealMapper;
    @Autowired
    private SetMealDishMapper setMealDishMapper;
    @Autowired
    private DishMapper dishMapper;


    /**
     * 新增套餐
     * @param setmealDTO
     */
    @Override
    @Transactional
    public void addSetmealAndDish(SetmealDTO setmealDTO) {
        //1、校验套餐名称的唯一性（新增一个根据套餐name查询的方法）
        Setmeal existingSetmeal=setMealMapper.getSetmealByName(setmealDTO.getName());
        if(existingSetmeal!=null){
            throw new RuntimeException(MessageConstant.SETMEAL_IS_NOTNULL);
        }
        //2、DTO转到entity
       Setmeal setmeal=new Setmeal();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        //3、新增保存套餐基础信息
       setMealMapper.insertSetmeal(setmeal);
        //4、数据回显拿到新增套餐的id，回填菜品数据
        Long id=setmeal.getId();
        //5、拿到DTO传来的菜品数据
        List <SetmealDish> setmealList=setmealDTO.getSetmealDishes();
        //6、判断是否有菜品数据并把套餐id赋值给每个菜品数据
        if(setmealList!=null && setmealList.size()>0){
            for (SetmealDish dishes : setmealList) {
              dishes.setSetmealId(id);
            }
            //7、批量插入菜品数据
            setMealDishMapper.addSetMealDishBatch(setmealList);
        }

    }

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
        //通过PageHelper插件实现分页
        PageHelper.startPage(setmealPageQueryDTO.getPage(),setmealPageQueryDTO.getPageSize());
        //调用数据层套餐分页查询的方法，把返回的数据包装成一个集合
        Page<SetmealVO>page=setMealMapper.pageQuery(setmealPageQueryDTO);
        //一共返回多少数据
        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 根据id查询套餐信息（套餐基本信息+包含的菜品信息）
     * @param id
     * @return
     */
    @Override
    public SetmealVO getSetMealById(Long id) {
        //1、通过套餐id查询套餐的基本信息
        Setmeal setmeal=setMealMapper.getSetmealById(id);
        //2、通过套餐id查询包含的菜品信息（多样用集合接收）
        List<SetmealDish> setmealDishes=setMealDishMapper.selectSetMealDishById(id);
        //3、整合SetmealVO返回数据到前端页面
        //把Setmeal实体类和SetmealDish实体类都放进SetmealVO中封装返回页面
        SetmealVO setmealVO=new SetmealVO();
        BeanUtils.copyProperties(setmeal,setmealVO);
        //判断是否有菜品信息，有的话就塞进SetmealVO中
        if(setmealDishes!=null&&setmealDishes.size()>0){
            setmealVO.setSetmealDishes(setmealDishes);
        }
        return setmealVO;
    }

    /**
     * 修改套餐
     * @param setmealDTO
     */
    @Override
    @Transactional
    public void updateSetMeal(SetmealDTO setmealDTO) {
        //套餐中的菜品处于”停售“状态的时候，抛出异常
        //需要调用dishMapper中的”根据id查询信息“的方法——去查询对应的菜品的id的状态
        //1、获取前端传来的菜品列表
        List<SetmealDish> setmealDisheList=setmealDTO.getSetmealDishes();
        if(setmealDisheList!=null&&setmealDisheList.size()>0){
            //2、遍历这些关联菜品
            for(SetmealDish setmealDish : setmealDisheList){
                //3、拿着菜品的id，去数据库查询
                Dish dish=dishMapper.selectByDishId(setmealDish.getDishId());
                //判断状态：一定要判断是否为空，防止传了脏数据
                if(dish!=null && dish.getStatus()==0){
                    throw new RuntimeException(MessageConstant.DISHSTATUS_IS_FAILED);
                }
            }
        }
        //拷贝属性：创建集合，把后端的vo数据放入实体类
        Setmeal setmeal=new Setmeal();
        BeanUtils.copyProperties(setmealDTO,setmeal);

        //1、调用修改套餐的方法修改保存
        setMealMapper.updateSetmeal(setmeal);
        //2、删除原来的菜品信息
        setMealDishMapper.deleteSetMealDishById(setmealDTO.getId());
        //3、添加新的菜品信息——添加之前要知道调用的的setmealId是什么，用for循环添加
        //获取放菜品的集合
        //不为空的话，就把这个要修改的id塞进这个菜品的集合中，告诉它接下来操作的对象
        List<SetmealDish>  setmealDishes=setmealDTO.getSetmealDishes();
        if(setmealDishes!=null&&setmealDishes.size()>0){
            //在循环中通过重新赋值id，把新插入和修改的套餐的id重新赋值给关联表对象
            for (SetmealDish dishes : setmealDishes) {
                dishes.setSetmealId(setmealDTO.getId());
            }
            setMealDishMapper.addSetMealDishBatch(setmealDishes);
        }
    }

    /**
     * 批量删除套餐
     * @param ids
     */
    @Override
    @Transactional
    public void deleteSetMealDish(List<Long> ids) {
         //第一部分
        // 首先考虑什么条件下不能删除：要求”在售状态下的套餐“不能删除，所以要校验套餐status
        //之后还应该考虑”这个套餐被某个订单使用了“不能直接物理删除——这个后面再考虑
        if(ids!=null&&ids.size()>0){
            for(Long id:ids){
                //1、根据id去查询这个套餐的详细信息
                Setmeal setmeal=setMealMapper.getSetmealById(id);
                //2、判断状态：起售状态不能删除
                if(setmeal.getStatus().equals(StatusConstant.ENABLE)){
                    throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ON_SALE);
                }
            }
        }
        //第二部分
        //停售状态，批量删除套餐
        for(Long id:ids){
            //1、删除套餐主表数据
            setMealMapper.deleteSetmealById(id);
            //2、删除套餐和菜品关联表数据
            setMealDishMapper.deleteSetMealDishById(id);
        }
    }

    /**
     * 套餐起售/停售
     * @param status
     * @param id
     */
    @Override
    public void enableOrDisable(Integer status, Long id) {
       setMealMapper.enableOrDisable(status,id);

    }

    /**
     * 用户端：根据分类id查询套餐基本信息
     * @param categoryId
     * @return
     */
    @Override
    public List<Setmeal> selectByCategoryId(Long categoryId){
        return setMealMapper.getSetmealByCategoryId(categoryId);
    }

    /**
     * 根据套餐id查询包含的菜品
     * @param setmealId
     * @return
     */
    @Override
    public List<DishItemVO> getDishBySetmealId(Long setmealId) {

        return setMealMapper.getDishBySetmealId(setmealId);
    }


}
