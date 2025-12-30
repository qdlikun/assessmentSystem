package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.AccommodationRecord;
import com.ruoyi.system.domain.AirlineDeparture;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AccommodationRecordMapper extends BaseMapper<AccommodationRecord> {
    int insertBatch(@Param("list") List<AccommodationRecord> list);
    int deleteByPersonId(Long personId);
    List<AccommodationRecord> selectByPersonId(@Param("personId") Long personId);
}