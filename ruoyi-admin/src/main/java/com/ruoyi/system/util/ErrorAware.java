package com.ruoyi.system.util;

/**
 * 错误感知接口
 */
public interface ErrorAware {
    void setParseError(boolean error);
    boolean hasParseError();
}