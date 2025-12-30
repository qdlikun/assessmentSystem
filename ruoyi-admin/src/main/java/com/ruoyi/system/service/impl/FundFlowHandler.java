package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.FundFlow;
import com.ruoyi.system.mapper.FundFlowMapper;
import com.ruoyi.system.processor.impl.DateProcessor;
import com.ruoyi.system.service.DataImportHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 资金流水导入处理器
 */
@Service("flowHandler") // 注意这里的bean名称，用于后续依赖注入
public class FundFlowHandler implements DataImportHandler<FundFlow> {
    private static final Logger log = LoggerFactory.getLogger(FundFlowHandler.class);
    @Autowired
    private FundFlowMapper fundFlowMapper;

    @Override
    public void setCommonFields(FundFlow flow, Long caseId, String platform, String username) {
        // 设置公共字段
        flow.setCaseId(caseId);
        flow.setPlatform(platform);
        flow.setCreateBy(username);
        flow.setCreateTime(new Date());

        // 资金流水特有逻辑：清理交易单号
        if (flow.getTransactionNo() != null) {
            flow.setTransactionNo(flow.getTransactionNo().trim());
        }
    }

    @Override
    public void batchInsert(List<FundFlow> entities) {
        // 批量插入资金流水数据
        //fundFlowMapper.batchInsert(entities);
        int batchSize = 1000; // 根据测试调整
        int total = entities.size();

        for (int i = 0; i < total; i += batchSize) {
            int end = Math.min(i + batchSize, total);
            List<FundFlow> batch = entities.subList(i, end);

            try {
                int affected = fundFlowMapper.batchInsert(batch);
                if (affected != batch.size()) {
                    log.warn("批量插入部分失败: 预期={}, 实际={}", batch.size(), affected);
                    // 失败记录单独插入
                    fundFlowMapper.batchInsert(batch);
                }
            } catch (Exception e) {
                log.error("批量插入失败: 批次{}-{}", i, end, e);
                insertOneByOne(batch); // 降级为单条插入
            }
        }

    }
    /**
     * 获取失败记录的详细信息
     */
    private String getFailedRecordInfo(FundFlow flow, Exception e) {
        StringBuilder info = new StringBuilder();
        info.append("交易号=").append(flow.getTransactionNo())
                .append(", 金额=").append(flow.getAmount())
                .append(", 收支=").append(flow.getDirection())
                .append(", 错误=").append(e.getMessage());
        return info.toString();
    }
    /**
     * 单条插入（安全模式）
     */
    private void insertOneByOne(List<FundFlow> entities) {
        int successCount = 0;
        for (int i = 0; i < entities.size(); i++) {
            FundFlow flow = entities.get(i);
            try {
                fundFlowMapper.insertFundFlow(flow);
                successCount++;
                log.debug("成功插入资金流水记录: 交易号={}", flow.getTransactionNo());
            } catch (Exception e) {
                log.error("插入失败 [记录 {}]: {}", i + 1, flow);
                log.error("失败原因: ", e);

                // 打印SQL和参数
                log.error("SQL: {}", getInsertSql(flow));
                log.error("参数: {}", flow.toString());
            }
        }
        log.info("单条插入结果: 成功 {}/{}", successCount, entities.size());
    }
    /**
     * 获取插入SQL（模拟）
     */
    private String getInsertSql(FundFlow flow) {
        return String.format(
                "INSERT INTO t_fund_flow (transaction_no, amount, case_id, platform) " +
                        "VALUES ('%s', %f, '%s', %d, '%s')",
                flow.getTransactionNo(),
                flow.getAmount(),

                flow.getCaseId(),
                flow.getPlatform()
        );
    }

    @Override
    public Class<FundFlow> getEntityClass() {
        // 返回资金流水实体类
        return FundFlow.class;
    }
}