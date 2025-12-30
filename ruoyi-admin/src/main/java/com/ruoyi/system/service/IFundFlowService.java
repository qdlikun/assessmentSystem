package com.ruoyi.system.service;

import org.springframework.web.multipart.MultipartFile;

public interface IFundFlowService {
    String importFlow(MultipartFile file, String platform,Long caseId);
}