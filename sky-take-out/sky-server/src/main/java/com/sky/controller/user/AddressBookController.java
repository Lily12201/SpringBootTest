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

}
