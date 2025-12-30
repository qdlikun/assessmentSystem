package com.ruoyi.system.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.service.IFullFieldQueryService;

/**
 * 全字段查询控制器
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/fund/query")
public class FullFieldQueryController extends BaseController {

    @Autowired
    private IFullFieldQueryService fullFieldQueryService;

    /**
     * 全字段查询接口
     */
    @Log(title = "资金流水查询", businessType = BusinessType.OTHER)
    @PostMapping("/fullField")
    public AjaxResult queryFundFlow(@RequestBody FullFieldQueryRequest request) {
        // 添加日志验证
        System.out.println("pageNum: " + request.getPageNum());
        System.out.println("pageSize: " + request.getPageSize());
        PageInfo<Map<String, Object>> pageInfo = fullFieldQueryService.queryFundFlow(request);
        return AjaxResult.success(pageInfo);
    }

    /**
     * 获取字段选项接口
     */
    @PostMapping("/fieldOptions")
    public AjaxResult getFieldOptions(@RequestBody FieldOptionsRequest request) {
        Map<String, Object> options = fullFieldQueryService.getFieldOptions(request);
        return AjaxResult.success(options);
    }
}

