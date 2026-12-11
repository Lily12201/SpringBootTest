package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetMealMapper setmealMapper;

    /**
     * 新增分类
     * @param categoryDTO
     */
    @Override
    public void addCategory(CategoryDTO categoryDTO) {
        //1、检查分类名称是否是唯一的
       Category existingCategory= categoryMapper.getByName(String.valueOf(categoryDTO.getName()));
        if(existingCategory!=null){
            //如果查到一样的name，说明分类名称已经存在，要抛出异常
            throw new RuntimeException(MessageConstant.CATEGORY_IS_NOTNULL);
        }
        //2、将DTO转换为Entity字段
        Category category=new Category();
        BeanUtils.copyProperties(categoryDTO,category);

        //3、补充业务规则要求的固定字段
        //设置状态默认为1
        category.setStatus(StatusConstant.ENABLE);

        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        //根据”新增员工“中的方法，动态获取当前操作人id
        category.setCreateUser(BaseContext.getCurrentId());
        category.setUpdateUser(BaseContext.getCurrentId());
        categoryMapper.addCategory(category);
    }

    /**
     * 分类分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO) {
        //通过pageHelper插件实现分页查询
        //其中有两个参数：一个是从哪儿开始查，另一个是查询多少个
        //1、开启分页
        PageHelper.startPage(categoryPageQueryDTO.getPage(), categoryPageQueryDTO.getPageSize());
        //2、执行查询
        Page<Category> page=categoryMapper.pageQuery(categoryPageQueryDTO);
        //3、返回结果
        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 启用。禁止分类
     * @param id
     * @param status
     */
    @Override
    public void enableOrDisable(long id, Integer status) {
        categoryMapper.enableOrDisable(id,status);
    }

    /**
     * 修改分类
     * @param categoryDTO
     */
    @Override
    public void updateCategory(CategoryDTO categoryDTO) {
        //1、需要加上限制：不可以修改程同名的“分类名称”
        Category existingCategory= categoryMapper.getByName(categoryDTO.getName());
        //查到数据，并且不是当前自己的分类名字id（数据库的id！=前端传来的id）
        if(existingCategory!=null && !existingCategory.getId().equals(categoryDTO.getId())){
            throw new RuntimeException(MessageConstant.CATEGORY_IS_NOTNULL);
        }
        //2、DTO拷贝到实体
       Category category=new Category();
       BeanUtils.copyProperties(categoryDTO,category);
       //3、补齐修改时间和修改人
        category.setUpdateTime(LocalDateTime.now());
        category.setUpdateUser(BaseContext.getCurrentId());
        categoryMapper.updateCategory(category);
    }

    /**
     * 根据id删除分类
     * @param id
     */
    @Override
    public void deleteById(Long id) {
        //1、去dish去查询，这个分类下有没有菜品
        Integer dishCount=dishMapper.countByCategoryId(id);
        //如果查出的数量大于0，说明有菜品关联，抛出异常
        if(dishCount>0){
            throw new RuntimeException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }
        //2、去setmeal表中查，这个分类下有没有套餐
        Integer setmealCount=setmealMapper.countByCategoryId(id);
        if(setmealCount>0){
            throw new RuntimeException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }
        //3、如果上面两个拦截都没触发，说明没有菜品和套餐关联，可以安全删除这个分类
        categoryMapper.deleteById(id);
    }

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    @Override
    public List<Category> listTypeCategory(Integer type) {
        //直接构造一个Category对象，把前端传来的type塞进去
        Category category=new Category();
        category.setType(type);
        //调用Mapper返回list
        return  categoryMapper.listTypeCategory(category);
    }


    /**
     * 用户端：根据类型查询分类，展示类型在小程序界面
     * @param type
     * @return
     */
    @Override
    public List<Category> listByTypeUser(Integer type) {
        Category category=new Category();
        category.setType(type);
        category.setStatus(StatusConstant.ENABLE);

        return categoryMapper.listTypeCategory(category);
    }


}
