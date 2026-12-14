package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.Setmeal;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜品管理服务层
 */
@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetMealDishMapper setMealDishMapper;

    /**
     * 新增菜品
     * @param dishDTO
     */
    @Override
    @Transactional
    public void addDishAndFlavor(DishDTO dishDTO) {
        //校验name是否唯一性：拿到前端传来的菜名去数据库中查询
        Dish existingDish=dishMapper.getByName(dishDTO.getName());
        if(existingDish!=null){
            throw new RuntimeException(MessageConstant.DISHNAME_IS_NOTNULL);
        }

        //1、DTO转entity
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        //2、保存新增菜品
        dishMapper.addDish(dish);
        //3、拿到新菜品的id，回填菜品口味
        Long dishId = dish.getId();
        //4、从DTO中获取口味数据
        List<DishFlavor>flavors = dishDTO.getFlavors();
        //5、判断是否有口味
        if(flavors!=null && !flavors.isEmpty()){
            //6、给每一个口味赋值刚生成的dishId
            for(DishFlavor flavor:flavors){
               flavor.setDishId(dishId);
            }
            //7、批量插入口味
            dishFlavorMapper.addFlavorBatch(flavors);
        }

    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        //通过pageHelper插件实现分页查询
        //其中有两个参数：一个是从哪儿开始查，另一个是查询多少个
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        //有name需要用动态查询去查，没有name就不需要用动态查询去查了
        Page<DishVO> page=dishMapper.pageQuery(dishPageQueryDTO);
        //总记录：一共有多少条数据
        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 通过DishId获取菜品信息以及口味信息
     * @param id
     * @return
     */
    @Override
    public DishVO getDishByDishId(Long id) {
        //通过dishId获取菜品信息
        Dish dish=dishMapper.selectByDishId(id);
        //通过dishId获取当前菜品的口味信息
        List<DishFlavor> dishFlavors=dishFlavorMapper.selectFlavorByDishId(id);
        //整合DishVO返回数据
        DishVO dishVO=new DishVO();
        BeanUtils.copyProperties(dish,dishVO);
        //判断当前是否有口味信息
        if(dishFlavors!=null && dishFlavors.size()>0){
           dishVO.setFlavors(dishFlavors);
        }

        return dishVO;
    }

    /**
     * 修改菜品信息
     * @param dishDTO
     */
    @Override
    @Transactional
    public void updateDish(DishDTO dishDTO) {
        //修改菜品信息
        Dish dish=new Dish();
        BeanUtils.copyProperties(dishDTO,dish);

        //调用修改菜品信息的方法
        dishMapper.updateDish(dish);
        //删除口味信息
        dishFlavorMapper.deleteFlavorByDishId(dish.getId());
        //添加新的口味信息
        List<DishFlavor>flavors=dishDTO.getFlavors();
        if(flavors!=null && flavors.size()>0){
            for(DishFlavor flavor:flavors){
                flavor.setDishId(dishDTO.getId());

            }
            dishFlavorMapper.addFlavorBatch(flavors);
        }

    }

    /**
     * 删除菜品
     * @param ids
     */
    @Override
    @Transactional
    public void deleteDishByDishId(List<Long> ids) {
        if(ids!=null && ids.size()>0){
            //1、先根据id查询菜品，校验菜品状态，抛出异常
            for(Long id:ids){
                Dish dish=dishMapper.selectByDishId(id);
                if(dish!=null){
                    if(dish.getStatus().equals(StatusConstant.ENABLE)){
                        throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
                    }
                }
            }

            //2、再次判断当前传递的菜品ID是否存在于某个套餐内；如果存在则抛出异常
            for(Long id:ids){
                List<Setmeal> setmealList= setMealDishMapper.selectSetMealByDishId(id);
                if(setmealList!=null&&setmealList.size()>0){
                    throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
                }
            }

            //3、再批量删除菜品信息
            for(Long id:ids){
                //批量删除菜品信息
                dishMapper.deleteByDishId(id);
                //批量删除口味信息
                dishFlavorMapper.deleteFlavorByDishId(id);
            }
        }

    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @Override
    public List<Dish> listByCategoryId(Long categoryId) {
        return dishMapper.selectByCategoryId(categoryId);
    }

    /**
     * 菜品起售，停售
     * @param status
     * @param id
     */
    @Override
    public void enableOrDisable(Integer status, Long id) {
        dishMapper.enableOrDisable(id,status);

    }

    /**
     * 用户端：根据分类Id查询菜品（基本菜品+口味信息）
     * @param categoryId
     * @return
     */
    @Override
    public List<DishVO> getDishByCategoryId(Long categoryId) {
        //1、通过分类id查询菜品基础信息（关联分类表拿到分类名称）
        List<DishVO> dishVOList=dishMapper.listDishesByCategoryId(categoryId);

        //如果没有菜品，直接返回空集合
        if(dishVOList == null || dishVOList.size()==0){
            return new ArrayList<>();
        }

        //2、取出所有菜品id，批量查询对应的口味信息
        List<Long> dishIdList=dishVOList.stream().map(DishVO::getId).collect(Collectors.toList());
        //拿这批id一次查询所有口味
        List<DishFlavor> flavorList=dishFlavorMapper.selectFlavorByDishIds(dishIdList);

        //按菜品id分组
        Map<Long,List<DishFlavor>> flavorMap=flavorList.stream().collect(Collectors.groupingBy(DishFlavor::getDishId));

        //3、循环整合，把口味放进DishVO返回前端
        for(DishVO dishVO:dishVOList){
            List<DishFlavor> dishFlavorList=flavorMap.get(dishVO.getId());
            if(dishFlavorList!=null&&dishFlavorList.size()>0){
                dishVO.setFlavors(dishFlavorList);
            }
        }
        return dishVOList;
    }


}
