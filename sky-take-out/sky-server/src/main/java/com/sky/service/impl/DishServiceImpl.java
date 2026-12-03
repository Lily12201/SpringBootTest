package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜品管理服务层
 */
@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    /**
     * 新增菜品
     * @param dishDTO
     */
    @Override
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
        Page<Dish> page=dishMapper.pageQuery(dishPageQueryDTO);
        //总记录：一共有多少条数据
        return new PageResult(page.getTotal(),page.getResult());
    }


}
