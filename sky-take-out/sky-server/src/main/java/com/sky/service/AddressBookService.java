package com.sky.service;

import com.sky.entity.AddressBook;

/**
 * 地址管理服务层接口
 */
public interface AddressBookService {

    /**
     * 新增地址
     * @param addressBook
     */
    void addaddressBookByuserId(AddressBook addressBook);
}
