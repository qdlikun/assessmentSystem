package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.FundFlow;
import com.ruoyi.system.domain.FieldMapping;
import com.ruoyi.system.mapper.FieldMappingMapper;
import com.ruoyi.system.mapper.FundFlowMapper;
import com.ruoyi.system.parser.IFileParser;
import com.ruoyi.system.service.IFundFlowService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class FundFlowServiceImpl implements IFundFlowService {

    private static final Logger log = LoggerFactory.getLogger(FundFlowServiceImpl.class);

    @Autowired
    private IFileParser genericParser;

    @Autowired
    private FundFlowMapper fundFlowMapper;

    @Autowired
    private FieldMappingMapper fieldMappingMapper;

    @Override
    @Transactional
    public String importFlow(MultipartFile file, String platform, Long caseId) {
        try (InputStream is = file.getInputStream()) {
            if ("AUTO".equalsIgnoreCase(platform)) {
                platform = detectPlatform(file.getOriginalFilename());
            }
// 检测文件格式
            String fileFormat = detectFileFormat(file.getOriginalFilename());
            // 获取字段映射配置
            List<FieldMapping> mappings = fieldMappingMapper.selectByPlatform(platform);

            // 解析文件
            List<FundFlow> flows = genericParser.parse(is, platform,fileFormat, mappings);

            int successCount = 0;
            for (FundFlow flow : flows) {
                try {
                    // 设置案件ID和平台类型
                    flow.setCaseId(caseId);
                    flow.setPlatform(platform);

                    // 验证必填字段
                    validateFundFlow(flow);

                    // 检查交易号是否已存在
                    if (fundFlowMapper.selectByTransactionNo(flow.getTransactionNo(), caseId) == null) {
                        // 设置创建信息
                        //flow.setCreateBy(getCurrentUsername());
                        flow.setCreateTime(new Date());

                        fundFlowMapper.insertFundFlow(flow);
                        successCount++;
                    }
                } catch (Exception e) {
                    log.error("保存资金记录失败: {}", e.getMessage());
                }
            }
            return "导入成功: " + successCount + "条记录";
        } catch (Exception e) {
            throw new ServiceException("导入失败: " + e.getMessage());
        }
    }

    private void validateFundFlow(FundFlow flow) {
        if (StringUtils.isEmpty(flow.getTransactionNo())) {
            throw new ServiceException("交易号不能为空");
        }
        if (flow.getAmount() == null || flow.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("金额必须大于0");
        }
        if (flow.getPaymentTime() == null) {
            throw new ServiceException("交易时间不能为空");
        }
    }

    private String detectPlatform(String fileName) {
        if (fileName.contains("alipay") || fileName.contains("支付宝")) {
            return "ALIPAY";
        } else if (fileName.contains("wechat") || fileName.contains("微信")) {
            return "WECHAT";
        } else if (fileName.contains("bank") || fileName.contains("银行")) {
            return "BANK";
        } else {
            return "ALIPAY"; // 默认
        }
    }
    private String detectFileFormat(String fileName) {
        if (fileName == null) return "csv";

        fileName = fileName.toLowerCase();
        if (fileName.endsWith(".csv")) return "csv";
        if (fileName.endsWith(".txt")) return "txt";
        if (fileName.endsWith(".xlsx") || fileName.endsWith(".xls")) return "excel";
        return "csv"; // 默认格式
    }

    private String getCurrentUsername() {
        // 实现获取当前登录用户的逻辑
        return "admin"; // 示例值
    }
}