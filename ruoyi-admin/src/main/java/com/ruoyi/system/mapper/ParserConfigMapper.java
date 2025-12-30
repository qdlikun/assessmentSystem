package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.FieldMapping;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ParserConfigMapper {
    List<FieldMapping> selectByPlatform(String platform);
}