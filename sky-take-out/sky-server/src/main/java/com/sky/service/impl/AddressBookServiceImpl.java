package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 地址管理服务层
 */
@Service
public class AddressBookServiceImpl implements AddressBookService {
    @Autowired
    private AddressBookMapper addressBookMapper;
    /**
     * 新增地址
     * @param addressBook
     */
    @Override
    public void addaddressBookByuserId(AddressBook addressBook) {
        //根据上下文拿到当前登录的用户ID，不能直接使用从前端使用的值
        addressBook.setUserId(BaseContext.getCurrentId());
        //新增的地址不是默认地址
        addressBook.setIsDefault(0);
        //调用数据层的方法
        addressBookMapper.insert(addressBook);
    }
}
