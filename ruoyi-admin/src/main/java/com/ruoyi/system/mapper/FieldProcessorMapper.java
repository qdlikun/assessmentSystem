package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.FieldProcessor;
import java.util.List;

public interface FieldProcessorMapper {
    List<FieldProcessor> selectAll();
    FieldProcessor selectByType(String processorType);
}