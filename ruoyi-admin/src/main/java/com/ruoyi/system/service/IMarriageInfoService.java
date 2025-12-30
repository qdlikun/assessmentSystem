package com.ruoyi.system.service;

import com.ruoyi.system.domain.MarriageInfo;
import java.util.List;

/**
 * 婚姻信息 服务层
 */
public interface IMarriageInfoService {
    /**
     * 查询婚姻信息
     *
     * @param id 婚姻信息ID
     * @return 婚姻信息
     */
    MarriageInfo selectMarriageInfoById(Long id);

    /**
     * 查询婚姻信息列表
     *
     * @param personId 人员ID
     * @return 婚姻信息集合
     */
    List<MarriageInfo> selectMarriageInfoByPersonId(Long personId);

    /**
     * 新增婚姻信息
     *
     * @param marriageInfo 婚姻信息
     * @return 结果
     */
    int insertMarriageInfo(MarriageInfo marriageInfo);

    /**
     * 修改婚姻信息
     *
     * @param marriageInfo 婚姻信息
     * @return 结果
     */
    int updateMarriageInfo(MarriageInfo marriageInfo);

    /**
     * 批量删除婚姻信息
     *
     * @param ids 需要删除的婚姻信息ID
     * @return 结果
     */
    int deleteMarriageInfoByIds(Long[] ids);

    /**
     * 导入婚姻信息
     *
     * @param marriageInfoList 婚姻信息列表
     * @return 结果
     */
    String importMarriageInfo(List<MarriageInfo> marriageInfoList);
}