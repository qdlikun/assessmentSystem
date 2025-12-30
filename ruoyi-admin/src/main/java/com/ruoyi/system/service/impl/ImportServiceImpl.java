package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.*;
import com.ruoyi.system.mapper.FundFlowMapper;
//import com.ruoyi.system.mapper.PersonMapper;
import com.ruoyi.system.parser.IFileParser;
import com.ruoyi.system.parser.ParserFactory;
import com.ruoyi.system.service.IFundFlowService;
import com.ruoyi.system.service.ImportService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ImportServiceImpl implements ImportService {

    private static final Logger log = LoggerFactory.getLogger(ImportServiceImpl.class);

    @Autowired
    private ParserFactory parserFactory;

    @Autowired
    private FundFlowMapper fundFlowMapper;
    @Autowired
    private IFundFlowService fundFlowService;
//    @Autowired
//    private PersonMapper personMapper;

    @Override
    @Transactional
    public ImportResult importData(String dataType, MultipartFile file, Long caseId, String platform) {
        switch (dataType.toLowerCase()) {
            case "fund":
                return importFundData(file, caseId, platform);
            case "person":
                return importPersonData(file, caseId);
            case "document":
                return importDocumentData(file, caseId);
            default:
                throw new ServiceException("不支持的数据类型: " + dataType);
        }
    }

    /**
     * 导入资金数据
     */
    private ImportResult importFundData(MultipartFile file, Long caseId, String platform) {
        try {
            String result = fundFlowService.importFlow(file, platform, caseId);
            return new ImportResult(0, 0, result); // 这里需要根据实际情况构造
        } catch (Exception e) {
            return new ImportResult(0, 0, "导入失败: " + e.getMessage());
        }
    }

    /**
     * 验证资金记录
     */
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

    /**
     * 导入人员数据
     */
    private ImportResult importPersonData(MultipartFile file, Long caseId) {
        ImportResult result = new ImportResult();
//        List<ImportError> errors = new ArrayList<>();
//
//        // TODO: 实现人员数据解析逻辑
//        // 这里使用模拟数据
//        List<Person> persons = new ArrayList<>();
//        for (int i = 0; i < 10; i++) {
//            Person person = new Person();
//            person.setName("人员" + (i + 1));
//            person.setIdCard("12345678901234567" + i);
//            person.setPhone("1380013800" + i);
//            person.setCaseId(caseId);
//            persons.add(person);
//        }
//
//        result.setTotalCount(persons.size());
//
//        for (int i = 0; i < persons.size(); i++) {
//            Person person = persons.get(i);
//            try {
//                // 验证必填字段
//                validatePerson(person);
//
//                // 检查身份证号是否已存在
//                if (personMapper.selectByIdCard(person.getIdCard(), caseId) == null) {
//                    // 设置创建信息
//                    person.setCreateBy(getCurrentUsername());
//                    person.setCreateTime(new Date());
//
//                    personMapper.insertPerson(person);
//                    result.setSuccessCount(result.getSuccessCount() + 1);
//                } else {
//                    errors.add(new ImportError(
//                            i + 1,
//                            "idCard",
//                            person.getIdCard(),
//                            "身份证号已存在"
//                    ));
//                    result.setFailCount(result.getFailCount() + 1);
//                }
//            } catch (Exception e) {
//                log.error("导入人员记录失败: {}", e.getMessage());
//                errors.add(new ImportError(
//                        i + 1,
//                        "ALL",
//                        person.toString(),
//                        e.getMessage()
//                ));
//                result.setFailCount(result.getFailCount() + 1);
//            }
//        }
//
//        result.setErrors(errors);
//        result.setMessage(generateResultMessage(result));
        return result;
    }

    /**
     * 验证人员信息
     */
    /*
    private void validatePerson(Person person) {
        if (StringUtils.isEmpty(person.getName())) {
            throw new ServiceException("姓名不能为空");
        }
        if (StringUtils.isEmpty(person.getIdCard())) {
            throw new ServiceException("身份证号不能为空");
        }
        if (person.getIdCard().length() != 18) {
            throw new ServiceException("身份证号长度必须为18位");
        }
    }
    */


    /**
     * 导入文档数据
     */
    private ImportResult importDocumentData(MultipartFile file, Long caseId) {
        ImportResult result = new ImportResult();

        // TODO: 实现文档导入逻辑
        // 这里使用模拟数据
        result.setTotalCount(1);

        try {
            // 保存文档到文件系统或数据库
            // documentService.saveDocument(file, caseId);

            result.setSuccessCount(1);
            result.setMessage("文档导入成功");
        } catch (Exception e) {
            result.setFailCount(1);
            result.setMessage("文档导入失败: " + e.getMessage());

            List<ImportError> errors = new ArrayList<>();
            errors.add(new ImportError(
                    1,
                    "ALL",
                    file.getOriginalFilename(),
                    e.getMessage()
            ));
            result.setErrors(errors);
        }

        return result;
    }

    /**
     * 生成结果消息
     */
    private String generateResultMessage(ImportResult result) {
        if (result.getTotalCount() == 0) {
            return "未导入任何记录";
        }

        if (result.getFailCount() == 0) {
            return String.format("导入成功: %d条记录", result.getSuccessCount());
        }

        if (result.getSuccessCount() == 0) {
            return String.format("导入失败: %d条记录", result.getFailCount());
        }

        return String.format("导入完成: 成功%d条, 失败%d条",
                result.getSuccessCount(), result.getFailCount());
    }

    /**
     * 获取当前登录用户名
     */
    private String getCurrentUsername() {
        // 实现获取当前登录用户的逻辑
        // 例如：SecurityUtils.getUsername();
        return "admin"; // 示例值
    }
}