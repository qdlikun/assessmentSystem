package com.ruoyi.system.controller;



import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.service.IFundFlowService;
import com.ruoyi.system.service.IIpParseService;
import com.ruoyi.system.service.ImportProgressService;
import com.ruoyi.system.service.impl.AsyncImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/fund/flow")
public class FundFlowController extends BaseController {

    @Autowired
    private IFundFlowService fundFlowService;
    @Value("${ruoyi.upload.path}")
    private String uploadPath;
    @PostMapping("/import")
    public R importFlow(@RequestParam("file") MultipartFile file,
                        @RequestParam(value = "platform", defaultValue = "AUTO") String platform,
                        @RequestParam("caseId") Long caseId) { // 添加案件ID参数
        try {
            String result = fundFlowService.importFlow(file, platform, caseId);
            return R.ok(result);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }
    @Autowired
    private AsyncImportService asyncImportService;

    @Autowired
    private ImportProgressService importProgressService;
    @Autowired
    private IIpParseService iIpParseService;

    @PostMapping("/importasync")
    public AjaxResult importFlowAsync(
            @RequestParam("file") MultipartFile file,
            @RequestParam String importType, // 新增：导入类型参数
            @RequestParam String platform,
            @RequestParam Long caseId,
            @RequestParam String sessionId) {

        // 检查文件大小
        long maxSize = 100 * 1024 * 1024; // 100MB
        if (file.getSize() > maxSize) {
            return AjaxResult.error("文件过大，最大支持100MB");
        }

        try {
            String username = getCurrentUsername();
            // 1. 保存文件到配置路径
            Path savedFilePath = saveUploadedFile(file, sessionId);

            // 2. 调用异步服务（传递文件路径）

            asyncImportService.importFileAsync(savedFilePath,importType, platform, caseId, username, sessionId);
            //asyncImportService.importFileAsync(file, platform, caseId, username, sessionId);
            return AjaxResult.success("文件导入已开始处理");
        } catch (Exception e) {
            return AjaxResult.error("导入失败: " + e.getMessage());
        }
    }
    /**
     * 保存上传文件到配置路径
     */
    private Path saveUploadedFile(MultipartFile file, String sessionId) throws Exception {
        // 获取配置的上传路径
        Path uploadDir = Paths.get(uploadPath);

        // 确保目录存在
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String fileName = sessionId + "_" + originalFilename;

        // 保存文件
        Path targetPath = uploadDir.resolve(fileName);
        file.transferTo(targetPath.toFile());

        return targetPath;
    }

    @GetMapping("/progress")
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
            // Sheet相关字段
            result.put("currentSheet", progress.getCurrentSheet());
            result.put("processedSheets", progress.getProcessedSheets());
            result.put("totalSheets", progress.getTotalSheets());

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
    @GetMapping("/updateip")
    public AjaxResult updateip() {
        try {

            iIpParseService.parseIpForNewRecords();
            return AjaxResult.success("ip处理完成");
        } catch (Exception e) {

            return AjaxResult.error(e.getMessage());
        }
    }

    private String getCurrentUsername() {
        // 获取当前登录用户名
        return SecurityUtils.getUsername();
    }
}