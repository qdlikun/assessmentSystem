package com.ruoyi.system.mapper;

import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.system.domain.PersonArchive;
import java.util.List;

/**
 * 人员电子档案 Mapper接口
 */
public interface PersonArchiveMapper {
    /**
     * 查询人员电子档案列表
     *
     * @param personArchive 查询参数
     * @return 人员电子档案集合
     */
    List<PersonArchive> selectPersonArchiveList(PersonArchive personArchive);

    /**
     * 通过ID查询人员电子档案
     *
     * @param id 人员ID
     * @return 人员电子档案
     */
    PersonArchive selectPersonArchiveById(Long id);

    /**
     * 通过身份证号查询人员电子档案
     *
     * @param idCard 身份证号
     * @return 人员电子档案
     */
    PersonArchive selectPersonArchiveByIdCard(String idCard);

    /**
     * 新增人员电子档案
     *
     * @param personArchive 人员电子档案
     * @return 结果
     */
    int insertPersonArchive(PersonArchive personArchive);

    /**
     * 修改人员电子档案
     *
     * @param personArchive 人员电子档案
     * @return 结果
     */
    int updatePersonArchive(PersonArchive personArchive);

    /**
     * 批量删除人员电子档案
     *
     * @param ids 需要删除的人员ID数组
     * @return 结果
     */
    int deletePersonArchiveByIds(Long[] ids);

    List<PersonArchive> selectByCaseId(Long caseId);
}