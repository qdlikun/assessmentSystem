package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.PersonPhones;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 电话号码 Mapper接口
 */
public interface PersonPhonesMapper {
    /**
     * 查询电话号码列表
     *
     * @param personId 人员ID
     * @return 电话号码集合
     */
    List<PersonPhones> selectByPersonId(Long personId);

    /**
     * 新增电话号码
     *
     * @param personPhones 电话号码
     * @return 结果
     */
    int insertPersonPhone(PersonPhones personPhones);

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
    int deleteByPersonId(Long personId);

}