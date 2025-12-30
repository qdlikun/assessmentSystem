package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.EducationInfo;
import com.ruoyi.system.domain.EntryExitRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface EntryExitRecordMapper {
    int insertBatch(@Param("list") List<EntryExitRecord> list);
    int deleteByPersonId(Long personId);
    List<EntryExitRecord> selectByPersonId(@Param("personId") Long personId);
}