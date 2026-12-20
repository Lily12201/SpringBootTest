package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.Id;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        addressBook.setIsDefault(StatusConstant.DISABLE);
        //需要将第一个新增地址设置为默认地址,需要新增地址的ID，然后设置地址状态，需要用数据回显
        //判断当前用户是否是第一次新增地址
        List<AddressBook> addressBookList=addressBookMapper.addressBookListByuserId(addressBook);
        if(addressBookList.size() == 0){
            //将新增的地址设置为默认地址
            addressBook.setIsDefault(StatusConstant.ENABLE);
            //调用数据层的方法
            addressBookMapper.insert(addressBook);
        }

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
     * 4、根据id查询地址
     * @param id
     * @param userId
     * @return
     */
    @Override
    public AddressBook getaddressById(Long id, Long userId) {
        //、只根据地址id查询
        AddressBook addressBook = addressBookMapper.getaddressById(id);
        //判断地址是否存在，以及是否属于当前用户
        if(addressBook == null || !addressBook.getUserId().equals(userId)){
            return null;
        }
        return addressBook;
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
     * 6、根据id删除地址信息
     * @param id
     * @param userId
     */
    @Override
    @Transactional
    public void deleteById(Long id, Long userId) {

        //通过id可以获取当前的地址信息，判断当前的地址是否是默认地址，删除的是默认地址，要删除之后设置新的默认地址
        //否的话就直接删了即可
        //1、先根据id查询地址
        AddressBook addressBook1=addressBookMapper.getaddressById(id);
        //2、地址不存在，或者不属于当前用户，查不到就结束
        if(addressBook1 == null || !addressBook1.getUserId().equals(userId)){
            return;
        }
        //3、封装删除条件
        AddressBook addressBook=new AddressBook();
        addressBook.setUserId(userId);
        addressBook.setId(id);

        //4、、记录删除前是默认地址状态
        Integer isDefault=addressBook1.getIsDefault();
        //5、删除地址
        addressBookMapper.deleteById(addressBook);
        //6、删除的是默认地址，设置新的地址
        if(isDefault !=null&&isDefault==1){
            //获取所有的地址
            List<AddressBook> addressBookList=addressBookMapper.addressBookListByuserId(addressBook);
            if(addressBookList !=null && addressBookList.size()>0){
                //封装“要修改哪一条、改成什么”
                AddressBook newDefault=new AddressBook();
                //拿到所有地址中的第一个地址和id
                newDefault.setId(addressBookList.get(0).getId());
                //限定只能修改当前登录用户的地址
                newDefault.setUserId(userId);
                newDefault.setIsDefault(StatusConstant.ENABLE);
                addressBookMapper.updateById(newDefault);
            }
        }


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
