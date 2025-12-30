package com.ruoyi.system.service;

import com.ruoyi.system.domain.PassportInfo;
import java.util.List;

/**
 * 出入境证件 服务层
 */
public interface IPassportInfoService {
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
     * @param ids 需要删除的证件ID
     * @return 结果
     */
    int deletePassportInfoByIds(Long[] ids);

    /**
     * 导入出入境证件信息
     *
     * @param passportInfoList 出入境证件信息列表
     * @return 结果
     */
    String importPassportInfo(List<PassportInfo> passportInfoList);
}