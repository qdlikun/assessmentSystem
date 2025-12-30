package com.ruoyi.system.service;

import com.github.pagehelper.PageInfo;
import com.ruoyi.system.controller.FieldOptionsRequest;
import com.ruoyi.system.controller.FullFieldQueryRequest;

import java.util.List;
import java.util.Map;

/**
 * 全字段查询服务接口
 * 
 * @author ruoyi
 */
public interface IFullFieldQueryService {
    
    /**
     * 执行全字段查询
     */
    //List<Map<String, Object>> queryFundFlow(FullFieldQueryRequest request);
    PageInfo<Map<String, Object>> queryFundFlow(FullFieldQueryRequest request);

    /**
     * 获取字段选项
     */
    Map<String, Object> getFieldOptions(FieldOptionsRequest request);
}
