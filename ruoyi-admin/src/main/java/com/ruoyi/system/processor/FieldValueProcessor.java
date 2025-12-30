package com.ruoyi.system.processor;

import java.util.Map;

public interface FieldValueProcessor {
    Object process(String value, Map<String, Object> config);
}
