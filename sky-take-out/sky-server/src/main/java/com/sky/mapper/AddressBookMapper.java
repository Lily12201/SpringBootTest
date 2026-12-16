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

    /**
     * 4、根据id查询地址
     * @param addressBook
     * @return
     */
    AddressBook getaddressById(AddressBook addressBook);

    /**
     * 5、根据id修改地址
     * @param addressBook
     */
    void updateById(AddressBook addressBook);

    /**
     * 6、根据id删除地址
     * @param addressBook
     */
    void deleteById(AddressBook addressBook);

    /**
     * 7、把当前登录用户的所有地址设置为非默认状态
     * @param addressBook
     */
    void updateDefaultByUserId(AddressBook addressBook);

    /**
     * 7、设置默认地址
     * @param addressBook
     */
    void updateDefault(AddressBook addressBook);
}
