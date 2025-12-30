package com.ruoyi.system.parser;

import com.ruoyi.system.domain.FieldMapping;

public interface ValueTransformer {
    Object transform(String rawValue, FieldMapping mapping);
}