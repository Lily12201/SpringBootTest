package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;

/**
 * 地址管理服务层接口
 */
public interface AddressBookService {

    /**
     * 1、新增地址
     * @param addressBook
     */
    void addaddressBookByuserId(AddressBook addressBook);

    /**
     * 2、查询当前登录用户的所有地址信息:根据当前登录的用户ID查询所有地址信息
     * @return
     */
    List<AddressBook> showaddressBook(Long userId);

    /**
     * 3、查询默认地址
     * @param userId
     * @return
     */
    AddressBook addressBookDefault(Long userId);
}
