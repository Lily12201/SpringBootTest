package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;

/**
 * 地址管理服务层接口
 */
public interface AddressBookService {

    /**
     * 新增地址
     * @param addressBook
     */
    void addaddressBookByuserId(AddressBook addressBook);

    /**
     * 查询当前登录用户的所有地址信息:根据当前登录的用户ID查询所有地址信息
     * @return
     */
    List<AddressBook> showaddressBook(Long userId);
}
