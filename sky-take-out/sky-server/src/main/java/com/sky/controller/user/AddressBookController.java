package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地址管理控制层
 */
@RestController
@RequestMapping("/user/addressBook")
@Slf4j
@Api("地址管理")
public class AddressBookController {
    @Autowired
    private AddressBookService addressBookService;
    /**
     * 1、新增地址
     * @param addressBook
     * @return
     */
    @PostMapping
    @ApiOperation("新增地址")
    public Result addaddressBookByuserId(@RequestBody AddressBook addressBook){
        log.info("新增地址:{}", addressBook);
        addressBookService.addaddressBookByuserId(addressBook);
        return Result.success();
    }

    /**
     * 2、查询当前登录用户的所有地址信息
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("查询当前登录用户的所有地址信息")
    public Result<List<AddressBook>> AddressBooklist(){
        Long userId= BaseContext.getCurrentId();
        List<AddressBook> addressBookList=addressBookService.showaddressBook(userId);
        return Result.success(addressBookList);
    }

    /**
     * 3、查询默认地址
     * 注意：这里默认地址只能有一个，所以查询的数据只能是一个结构，不用集合接收
     * @return
     */
    @GetMapping("default")
    @ApiOperation("查询默认地址")
    public Result<AddressBook> addressBookByDefault(){
        Long userId= BaseContext.getCurrentId();
        AddressBook addressBookDefault=addressBookService.addressBookDefault(userId);
        return Result.success(addressBookDefault);
    }

    /**
     * 4、根据id查询地址:先查询回显数据，再修改
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询地址")
    public Result<AddressBook> getaddressById(@PathVariable Long id){
        Long userId= BaseContext.getCurrentId();
        AddressBook addressBook=addressBookService.getaddressById(id,userId);
        return Result.success(addressBook);
    }

    /**
     * 5、根据id修改地址
     * @return
     */
    @PutMapping
    @ApiOperation("根据id修改地址")
    public Result<Void> updateAddressById(@RequestBody AddressBook addressBook){
        Long userId= BaseContext.getCurrentId();
        addressBook.setUserId(userId);
        addressBookService.updateAddressById(addressBook);
        return Result.success();
    }

    /**
     * 6、根据id删除地址
     * @param id
     * @return
     */
    @DeleteMapping
    @ApiOperation("根据id删除地址")
    public Result deleteAddressById(Long id){
        Long userId= BaseContext.getCurrentId();
        addressBookService.deleteById(id,userId);
        return Result.success();
    }

    /**
     * 7、设置默认地址
     * 也就是修改一下地址状态
     * @param addressBook
     * @return
     */
    @PutMapping("/default")
    @ApiOperation("设置默认地址")
    public Result setDefault(@RequestBody AddressBook addressBook){
        log.info("设置默认地址：{}",addressBook);
        Long userId= BaseContext.getCurrentId();
        addressBook.setUserId(userId);
        addressBookService.setDefault(addressBook);
        return Result.success();
    }
}
