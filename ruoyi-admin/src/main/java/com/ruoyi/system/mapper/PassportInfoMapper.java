package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.PassportInfo;
import com.ruoyi.system.domain.VehicleViolation;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
 * 出入境证件 Mapper接口
 */
public interface PassportInfoMapper {
    /**
     * 查询出入境证件信息
     *
     * @param id 证件ID
     * @return 出入境证件信息
     */
    PassportInfo selectPassportInfoById(Long id);

    /**
     * 查询出入境证件信息列表
     *
     * @param personId 人员ID
     * @return 出入境证件信息集合
     */
    List<PassportInfo> selectPassportInfoByPersonId(Long personId);

    /**
     * 通过证件号码查询出入境证件信息
     *
     * @param documentNumber 证件号码
     * @return 出入境证件信息
     */
    PassportInfo selectPassportInfoByNumber(String documentNumber);

    /**
     * 新增出入境证件信息
     *
     * @param passportInfo 出入境证件信息
     * @return 结果
     */
    int insertPassportInfo(PassportInfo passportInfo);

    /**
     * 修改出入境证件信息
     *
     * @param passportInfo 出入境证件信息
     * @return 结果
     */
    int updatePassportInfo(PassportInfo passportInfo);

    /**
     * 批量删除出入境证件信息
     *
     * @param ids 需要删除的证件ID数组
     * @return 结果
     */
    int deletePassportInfoByIds(Long[] ids);
    int insertBatch(@Param("list") List<PassportInfo> list);
    int deleteByPersonId(Long personId);
    List<PassportInfo> selectByPersonId(@org.apache.ibatis.annotations.Param("personId") Long personId);
}