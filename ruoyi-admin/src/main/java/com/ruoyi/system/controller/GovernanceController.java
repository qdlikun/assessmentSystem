package com.ruoyi.system.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.GovernanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/governance")
public class GovernanceController extends BaseController {

    @Autowired
    private GovernanceService governanceService;

    @PostMapping("/execute")
    public AjaxResult executeGovernance(@RequestBody Map<String, Object> params) {
        Long caseId = Long.parseLong(params.get("caseId").toString());
        List<String> options = (List<String>) params.get("options");
        Map<String, Object> result = governanceService.executeGovernance(caseId, options);
        return AjaxResult.success(result);
    }
}