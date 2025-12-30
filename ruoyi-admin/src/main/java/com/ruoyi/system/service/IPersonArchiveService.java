package com.ruoyi.system.service;

import com.ruoyi.system.domain.PersonArchive;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 人员电子档案 服务层
 */
public interface IPersonArchiveService {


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
     *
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
    /**
     * 导入人员电子档案数据
     *
     * @param file Excel文件
     * @return 导入结果消息
     */
    void importPersonArchive(MultipartFile file,Long caseId,String sessionId) throws Exception;
    List<PersonArchive> getSuspectsByCase(Long caseId);

    Map<String, Object>  getPersonDetail(Long id);


}