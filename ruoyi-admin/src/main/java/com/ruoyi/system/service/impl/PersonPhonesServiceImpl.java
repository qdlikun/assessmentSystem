package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.PersonPhones;
import com.ruoyi.system.mapper.PersonPhonesMapper;
import com.ruoyi.system.service.IPersonPhonesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 电话号码 服务层实现
 */
@Service
public class PersonPhonesServiceImpl implements IPersonPhonesService {

    @Autowired
    private PersonPhonesMapper personPhonesMapper;

    @Override
    public List<PersonPhones> selectPhonesByPersonId(Long personId) {
        return personPhonesMapper.selectByPersonId(personId);
    }

    @Override
    public int insertPersonPhone(PersonPhones personPhones) {
        return personPhonesMapper.insertPersonPhone(personPhones);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchInsertPersonPhones(List<PersonPhones> phonesList) {
        int count = 0;
        for (PersonPhones phone : phonesList) {
            count += insertPersonPhone(phone);
        }
        return count;
    }

    @Override
    public int deletePersonPhoneById(Long id) {
        return personPhonesMapper.deletePersonPhoneById(id);
    }

    @Override
    public int deletePhonesByPersonId(Long personId) {
        return personPhonesMapper.deletePhonesByPersonId(personId);
    }
}