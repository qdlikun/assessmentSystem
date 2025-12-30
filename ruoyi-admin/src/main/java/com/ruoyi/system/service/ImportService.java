package com.ruoyi.system.service;

import com.ruoyi.system.domain.ImportResult;
import org.springframework.web.multipart.MultipartFile;

public interface ImportService {
    ImportResult importData(String dataType, MultipartFile file, Long caseId, String platform);
}