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

    /**
     * 4、根据id查询地址
     * @param id
     * @param userId
     * @return
     */
    AddressBook getaddressById(Long id, Long userId);

    /**
     * 5、根据id修改地址
     * @param addressBook
     */
    void updateAddressById(AddressBook addressBook);

    /**
     * 6、根据id删除信息
     * @param id
     * @param userId
     */
    void deleteById(Long id, Long userId);

    /**
     * 7、设置默认地址
     * @param addressBook
     */
    void setDefault(AddressBook addressBook);
}
