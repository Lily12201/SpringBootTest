package com.sky.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 地址管理数据层接口
 */
@Mapper
public interface AddressBookMapper {

    /**
     * 新增地址
     * @param addressBook
     */
    void insert(AddressBook addressBook);

    /**
     * 2、查询当前登录用户的所有地址信息：根据当前用户ID
     * @param addressBook
     * @return
     */
    List<AddressBook> addressBookListByuserId(AddressBook addressBook);

    /**
     * 3、查询默认地址
     * @param addressBook
     * @return
     */
    AddressBook getByUserIdAndDefault(AddressBook addressBook);
}
