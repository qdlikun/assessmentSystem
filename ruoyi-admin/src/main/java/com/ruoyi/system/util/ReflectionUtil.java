package com.ruoyi.system.util;

import java.lang.reflect.Field;

public class ReflectionUtil {
    public static void setFieldValue(Object obj, String fieldName, Object value) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("设置字段值失败: " + fieldName, e);
        }
    }
}