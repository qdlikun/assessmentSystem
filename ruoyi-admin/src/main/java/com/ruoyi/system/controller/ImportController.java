package com.ruoyi.system.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.ImportResult;
import com.ruoyi.system.service.ImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/system/import")
public class ImportController {

    @Autowired
    private ImportService importService;

    @PostMapping
    public AjaxResult importData(
            @RequestParam("file") MultipartFile file,
            @RequestParam("caseId") Long caseId,
            @RequestParam("dataType") String dataType,
            @RequestParam(value = "platform", required = false) String platform
    ) {
        try {
            // 验证用户权限
            //if (!importService.hasPermissionForCase(caseId)) {
                //return AjaxResult.error("没有操作该案件的权限");
            //}

            // 执行导入
            ImportResult result = importService.importData(
                    dataType,
                    file,
                    caseId,
                    platform
            );

            return AjaxResult.success("导入成功", result);

        } catch (Exception e) {
            return AjaxResult.error("导入失败: " + e.getMessage());
        }
    }
}
