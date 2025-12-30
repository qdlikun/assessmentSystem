package com.ruoyi.system.service;

import com.ruoyi.system.domain.PersonPhones;
import java.util.List;

/**
 * 电话号码 服务层
 */
public interface IPersonPhonesService {
    /**
     * 查询电话号码列表
     *
     * @param personId 人员ID
     * @return 电话号码集合
     */
    List<PersonPhones> selectPhonesByPersonId(Long personId);

    /**
     * 新增电话号码
     *
     * @param personPhones 电话号码
     * @return 结果
     */
    int insertPersonPhone(PersonPhones personPhones);

    /**
     * 批量新增电话号码
     *
     * @param phonesList 电话号码列表
     * @return 结果
     */
    int batchInsertPersonPhones(List<PersonPhones> phonesList);

    /**
     * 删除电话号码
     *
     * @param id 电话号码ID
     * @return 结果
     */
    int deletePersonPhoneById(Long id);

    /**
     * 删除人员的所有电话号码
     *
     * @param personId 人员ID
     * @return 结果
     */
    int deletePhonesByPersonId(Long personId);
}