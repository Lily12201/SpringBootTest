package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        //1、从Conttoller封装的EmployeeLoginDTO中取出账号和密码
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //2、根据用户名查询数据库中的数据，查询这个用户名对应的员工
        Employee employee = employeeMapper.getByUsername(username);

        //3、依次判断3个校验
        //处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        // TODO 后期需要进行md5加密，然后再进行比对
        //MD5加密
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    /**
     * 新增员工
     * @param employeeDTO
     */
    @Override
    public void addEmployee(EmployeeDTO employeeDTO) {
        //加一个校验：用户账号名称与数据库中的账号名称相同时，不能”新增员工“
        String username = employeeDTO.getUsername();
        Employee existEmployee = employeeMapper.getByUsername(username);
        if (existEmployee != null) {
            throw new RuntimeException(MessageConstant.USERNAME_IS_USERD);
        }
        //相对于数据库中的表少了6条信息，所以需要补全Employee
        Employee employee = new Employee();

        //属性拷贝：拷贝的内容+拷贝的地方
        BeanUtils.copyProperties(employeeDTO, employee);

        //补齐缺少的6条数据
        //账号状态；调用StatusConstant状态常量中的状态
        employee.setStatus(StatusConstant.ENABLE);

        //账号的密码:调用密码常量中的默认密码123456+并且用MD5加密
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));

        //创建人、创建时间、修改人、修改时间
        //employee.setCreateTime(LocalDateTime.now());
        //employee.setUpdateTime(LocalDateTime.now());
        //employee.setCreateUser(BaseContext.getCurrentId());
       // employee.setUpdateUser(BaseContext.getCurrentId());

        //调用数据库的方法
        employeeMapper.insertEmployee(employee);

    }

    /**
     * 员工分页查询
     * @param employeePageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        //通过pageHelper插件实现分页查询
        //其中有两个参数：一个是从哪儿开始查，另一个是查询多少个
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        //然后形成一个page
        //有name需要用动态查询去查，没有name就不需要用动态查询去查了
        Page<Employee> page=employeeMapper.pageQuery(employeePageQueryDTO);
        //总记录：一共有多少条数据
        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 启用/禁用员工账号
     * @param id
     * @param status
     */
    @Override
    public void enableOrDisable(long id, Integer status) {

    employeeMapper.enableOrDisable(id,status);
    }

    /**
     * 根据id查询员工
     * @param id
     * @return
     */
    @Override
    public Employee getById(long id) {

       return employeeMapper.getById(id);
    }

    /**
     * 编辑/修改员工
     * @param employeeDTO
     */
    @Override
    public void updateEmployee(EmployeeDTO employeeDTO) {
        //DTO拷贝到实体
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        //只补更新的时间和更新人，创建时间和人、密码、状态不动
        // employee.setUpdateTime(LocalDateTime.now());
        //employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.updateEmployee(employee);
    }

    /**
     * 修改密码
     * @param passwordEditDTO
     */
    @Override
    public void updatePassword(PasswordEditDTO passwordEditDTO) {
        //原本：根据前端的empId找到数据库中需要修改的员工信息
      //修改：1、从登录上下文/拦截器的上下文获取员工id
        Long currentEmpId = BaseContext.getCurrentId();
        Employee  employee=  employeeMapper.getById(currentEmpId);
        //判空：防止数据库中员工被删除了，但是Token还没有过期
        if (employee == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        //2、前端的密码MD5加密后，再与数据库中加密的密码对比验证：异常报错，通过即可修改密码
      String  oldPasswordInput= DigestUtils.md5DigestAsHex(passwordEditDTO.getOldPassword().getBytes());
      //对比校验:前端输入和后端不相同就报错
      if( !employee.getPassword().equals(oldPasswordInput)){
          //不相同抛出异常信息
          throw new PasswordErrorException(MessageConstant.OLDPASSWORD_ERROR);
      }
      //3、通过后更新密码
        //更新时也要对”新密码“加密后存到数据库
        String newPassword=DigestUtils.md5DigestAsHex(passwordEditDTO.getNewPassword().getBytes());
      employee.setPassword(newPassword);
      employee.setUpdateTime(LocalDateTime.now());
      //执行更新
      employeeMapper.updatePassword(employee);
    }

}
