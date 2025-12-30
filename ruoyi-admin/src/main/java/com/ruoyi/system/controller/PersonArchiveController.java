package com.ruoyi.web.controller.system;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.PersonArchive;
import com.ruoyi.system.service.IPersonArchiveService;
import com.ruoyi.system.service.ImportProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/system/person")
public class PersonArchiveController extends BaseController {

    @Autowired
    private IPersonArchiveService personArchiveService;
    @Autowired
    private ImportProgressService importProgressService;
    /**
     * 获取人员电子档案列表
     */
    @GetMapping("/list")
    public TableDataInfo list(PersonArchive personArchive) {
        startPage();
        List<PersonArchive> list = personArchiveService.selectPersonArchiveList(personArchive);
        return getDataTable(list);
    }

    /**
     * 获取人员电子档案详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return AjaxResult.success(personArchiveService.selectPersonArchiveById(id));
    }

    /**
     * 新增人员电子档案
     */
    @Log(title = "人员电子档案", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PersonArchive personArchive) {
        return toAjax(personArchiveService.insertPersonArchive(personArchive));
    }

    /**
     * 修改人员电子档案
     */
    @Log(title = "人员电子档案", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PersonArchive personArchive) {
        return toAjax(personArchiveService.updatePersonArchive(personArchive));
    }

    /**
     * 删除人员电子档案
     */
    @Log(title = "人员电子档案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(personArchiveService.deletePersonArchiveByIds(ids));
    }

    /**
     * 导入人员电子档案数据
     */
    @Log(title = "人员电子档案", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(@RequestParam("file") MultipartFile file,
                                 @RequestParam Long caseId,
                                 @RequestParam String sessionId) throws Exception {
        try {
            // 检查文件是否为空
            if (file.isEmpty()) {
                return error("导入文件不能为空");
            }

            // 检查文件格式
            String fileName = file.getOriginalFilename();
            if (fileName == null ||
                    (!fileName.toLowerCase().endsWith(".xls") &&
                            !fileName.toLowerCase().endsWith(".xlsx"))) {
                return error("文件格式错误，请上传Excel文件");
            }

            // 调用导入服务
            personArchiveService.importPersonArchive(file,caseId,sessionId);
            return success("人员档案导入成功");
        } catch (Exception e) {
            logger.error("人员档案导入失败", e);
            return error("导入失败: " + e.getMessage());
        }
//        String message = personArchiveService.importPersonArchive(file);
//        return AjaxResult.success(message);
    }

    /**
     * 导出人员电子档案数据
     */
    @Log(title = "人员电子档案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PersonArchive personArchive) {
        List<PersonArchive> list = personArchiveService.selectPersonArchiveList(personArchive);
        ExcelUtil<PersonArchive> util = new ExcelUtil<>(PersonArchive.class);
        util.exportExcel(response, list, "人员电子档案数据");
    }
    /**
     * 获取导入进度
     */
    @GetMapping("/personprogress")
    public AjaxResult getProgress(@RequestParam String sessionId) {
        try {
            ImportProgressService.ImportProgress progress =
                    importProgressService.getProgress(sessionId);

            // 检查进度是否过期（超过30分钟）
            long currentTime = System.currentTimeMillis();
            long lastUpdate = progress.getLastUpdateTime();
            if (!progress.isCompleted() && !progress.isFailed() &&
                    (currentTime - lastUpdate) > 30 * 60 * 1000) {
                progress.setFailed(true);
                progress.setError("进度信息已过期");
            }

            // 创建返回对象，确保所有字段正确返回
            Map<String, Object> result = new HashMap<>();
            result.put("totalRecords", progress.getTotalRecords());
            result.put("percent", progress.getPercent());
            result.put("message", progress.getMessage());
            result.put("completed", progress.isCompleted());
            result.put("failed", progress.isFailed());
            result.put("error", progress.getError());
            result.put("insertedRecords", progress.getInsertedRecords());
            result.put("processedRecords", progress.getProcessedRecords());
            result.put("lastUpdateTime", progress.getLastUpdateTime());

            return AjaxResult.success(result);
        } catch (Exception e) {
            // 创建默认进度对象
            Map<String, Object> progress = new HashMap<>();
            progress.put("percent", 0);
            progress.put("message", "获取进度时出错");
            progress.put("error", e.getMessage());
            progress.put("failed", true);
            progress.put("processedRecords", 0);
            progress.put("insertedRecords", 0);
            progress.put("totalRecords", 0);
            return AjaxResult.success(progress);
        }
    }
    // 根据案件ID获取嫌疑人列表
    @GetMapping("/by-case")
    public ResponseEntity<List<Map<String, Object>>> getSuspectsByCase(@RequestParam Long caseId) {
        List<PersonArchive> suspects = personArchiveService.getSuspectsByCase(caseId);

        List<Map<String, Object>> result = suspects.stream().map(person -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", person.getId());
            map.put("name", person.getName());
            map.put("role", person.getRole());
            map.put("riskLevel", person.getRiskLevel());
            map.put("avatar", person.getAvatar());
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
    @GetMapping("/detail/{personId}")
    public AjaxResult getPersonDetail(@PathVariable Long personId) {
        Map<String, Object> personDetail = personArchiveService.getPersonDetail(personId);
        if (personDetail == null) {
            return AjaxResult.error("人员不存在");
        }
        return AjaxResult.success(personDetail);
    }
}