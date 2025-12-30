package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.AirlineDeparture;
import com.ruoyi.system.domain.VehicleArchive;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AirlineDepartureMapper extends BaseMapper<AirlineDeparture> {
    int insertBatch(@Param("list") List<AirlineDeparture> list);
    int deleteByPersonId(Long personId);
    List<AirlineDeparture> selectByPersonId(@Param("personId") Long personId);
}