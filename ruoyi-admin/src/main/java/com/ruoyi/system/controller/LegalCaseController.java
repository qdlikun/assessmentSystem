package com.ruoyi.system.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.LegalCase;
import com.ruoyi.system.service.ILegalCaseService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 案件管理Controller
 * 
 * @author ruoyi
 * @date 2025-09-22
 */
@RestController
@RequestMapping("/system/case")
public class LegalCaseController extends BaseController
{
    @Autowired
    private ILegalCaseService legalCaseService;

    /**
     * 查询案件管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:case:list')")
    @GetMapping("/list")
    public TableDataInfo list(LegalCase legalCase)
    {
        startPage();
        List<LegalCase> list = legalCaseService.selectLegalCaseList(legalCase);
        return getDataTable(list);
    }

    /**
     * 导出案件管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:case:export')")
    @Log(title = "案件管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, LegalCase legalCase)
    {
        List<LegalCase> list = legalCaseService.selectLegalCaseList(legalCase);
        ExcelUtil<LegalCase> util = new ExcelUtil<LegalCase>(LegalCase.class);
        util.exportExcel(response, list, "案件管理数据");
    }

    /**
     * 获取案件管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:case:query')")
    @GetMapping(value = "/{caseId}")
    public AjaxResult getInfo(@PathVariable("caseId") Long caseId)
    {
        return success(legalCaseService.selectLegalCaseByCaseId(caseId));
    }

    /**
     * 新增案件管理
     */
    @PreAuthorize("@ss.hasPermi('system:case:add')")
    @Log(title = "案件管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody LegalCase legalCase)
    {
        return toAjax(legalCaseService.insertLegalCase(legalCase));
    }

    /**
     * 修改案件管理
     */
    @PreAuthorize("@ss.hasPermi('system:case:edit')")
    @Log(title = "案件管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody LegalCase legalCase)
    {
        return toAjax(legalCaseService.updateLegalCase(legalCase));
    }

    /**
     * 删除案件管理
     */
    @PreAuthorize("@ss.hasPermi('system:case:remove')")
    @Log(title = "案件管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{caseIds}")
    public AjaxResult remove(@PathVariable Long[] caseIds)
    {
        return toAjax(legalCaseService.deleteLegalCaseByCaseIds(caseIds));
    }
    /**
     * 获取案件统计信息
     */
    @PreAuthorize("@ss.hasPermi('system:case:list')")
    @GetMapping("/stats")
    public AjaxResult getCaseStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCases", legalCaseService.getTotalCaseCount());
        stats.put("inProgress", legalCaseService.getInProgressCount());
        stats.put("completed", legalCaseService.getCompletedCount());
        return AjaxResult.success(stats);
    }
    /**
     * 获取最近案件列表
     * @param limit 返回的记录数
     */
    @PreAuthorize("@ss.hasPermi('system:case:list')")
    @GetMapping("/recent/{limit}")
    public AjaxResult getRecentCases(@PathVariable("limit") int limit) {
        return AjaxResult.success(legalCaseService.getRecentCases(limit));
    }
}
