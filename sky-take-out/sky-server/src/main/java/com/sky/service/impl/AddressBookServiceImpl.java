package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.Id;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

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

    /**
     * 2、查询当前登录用户的所有地址信息
     * @return
     */
    @Override
    public List<AddressBook> showaddressBook( Long userId) {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(userId);
        return addressBookMapper.addressBookListByuserId(addressBook);
    }

    /**
     * 3、查询默认地址
     * @param userId
     * @return
     */
    @Override
    public AddressBook addressBookDefault(Long userId) {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(userId);
        addressBook.setIsDefault(1);
        return addressBookMapper.getByUserIdAndDefault(addressBook);
    }
    /**
     * 4、
     * @param id
     * @param userId
     * @return
     */
    @Override
    public AddressBook getaddressById(Long id, Long userId) {
        AddressBook addressBook=new AddressBook();
        addressBook.setUserId(userId);
        addressBook.setId(id);
        return addressBookMapper.getaddressById(addressBook);
    }

    /**
     * 5、根据id修改地址
     * @param addressBook
     */
    @Override
    public void updateAddressById(AddressBook addressBook) {
        addressBookMapper.updateById(addressBook);
    }

    /**
     * 6、根据id删除信息
     * @param id
     * @param userId
     */
    @Override
    public void deleteById(Long id, Long userId) {
        AddressBook addressBook=new AddressBook();
        addressBook.setUserId(userId);
        addressBook.setId(id);
        addressBookMapper.deleteById(addressBook);

    }

    /**
     * 7、设置默认地址
     * @param addressBook
     */
    @Override
    public void setDefault(AddressBook addressBook) {
        //1、先把所有的地址状态改成0，避免新旧默认地址重复，有多个默认地址
        addressBook.setIsDefault(0);
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBookMapper.updateDefaultByUserId(addressBook);

        //2、设置新的默认地址
        addressBook.setIsDefault(1);
        addressBookMapper.updateDefault(addressBook);

    }


}
