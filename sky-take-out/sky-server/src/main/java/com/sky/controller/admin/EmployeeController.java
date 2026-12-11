package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
@Api("员工管理")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @PostMapping("/login")
    @ApiOperation("员工登录")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);
        //创建返回对象并进行赋值
        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }

    /**
     * 新增员工
     * @param employeeDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增员工")
    public Result<Void> addEmployee(@RequestBody EmployeeDTO employeeDTO) {
        //因为用来slf4j日志，每进入一个方法就会打印日志
        log.info("新增员工{}", employeeDTO);
        //调用数据库数据
        employeeService.addEmployee(employeeDTO);
        //返回成功。Result<T>属于统一返回结果封装类。不需要返回数据，只告诉前端：操作成功
        return Result.success();

    }

    /**
     * 员工分页查询
     * @param employeePageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("员工分页查询")
    public Result<PageResult> page(EmployeePageQueryDTO employeePageQueryDTO){
        log.info("分页查询:{}", employeePageQueryDTO);
        //调用和返回数据
        //因为登录和查询都有返回值类型，所以需要值接收
       PageResult pageResult= employeeService.pageQuery(employeePageQueryDTO);

       return Result.success(pageResult);

    }

    /**
     * 启用/禁用员工账号
     * @param status
     * @param id
     * @return
     * id放在Query参数（？id=xxx），不是放在路径里，所以路径上没有id
     */
    @PostMapping("/status/{status}")
    @ApiOperation("启用禁用员工账号")
    public Result<Void>enableOrDisable(@PathVariable Integer status,@RequestParam Long id){
        log.info("员工状态修改:id={},status={}", id,status);
        //调用服务层的数据
        employeeService.enableOrDisable(id,status);
        return Result.success();
    }

    /**
     * 根据id查询员工
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询员工")
    public Result<Employee> getById(@PathVariable long id){
        log.info("根据id查询员工：id={}",id);
        //直接调取服务层数据，因为查找的有返回值，需要接收
        Employee employee=employeeService.getById(id);
        return Result.success(employee);
    }

    /**
     * 编辑/修改员工
     * @param employeeDTO
     * @return
     */
    @PutMapping
    @ApiOperation("编辑员工")
    public Result<Void> update(@RequestBody EmployeeDTO employeeDTO){
        log.info("编辑员工:{}", employeeDTO);
        //调用服务层数据
        employeeService.updateEmployee(employeeDTO);
        return Result.success();
    }

    /**
     * 修改密码（前端部件在“工作台'页面)
     * @param passwordEditDTO
     * @return
     */
    @PutMapping("/editPassword")
    @ApiOperation("修改密码")
    public Result<Void>editPassword(@RequestBody PasswordEditDTO passwordEditDTO){
        log.info("修改密码:{}", passwordEditDTO);
        //返回修改值
        employeeService.updatePassword(passwordEditDTO);
        return Result.success();
    }


    /**
     * 退出
     *
     * @return
     */
    @PostMapping("/logout")
    @ApiOperation("员工退出")
    public Result<String> logout() {
        return Result.success();
    }

}
