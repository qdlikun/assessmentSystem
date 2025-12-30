package com.ruoyi.system.service;

import java.util.List;

/**
 * 通用数据导入处理器接口
 * @param <T> 实体类型
 */
public interface DataImportHandler<T> {
    /**
     * 设置公共字段
     * @param entity 实体对象
     * @param caseId 案件ID
     * @param platform 平台类型
     * @param username 用户名
     */
    void setCommonFields(T entity, Long caseId, String platform, String username);

    /**
     * 批量插入数据
     * @param entities 实体列表
     */
    void batchInsert(List<T> entities);

    /**
     * 获取实体类型
     * @return 实体类
     */
    Class<T> getEntityClass();
}