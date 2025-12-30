package com.ruoyi.system.task;

import com.ruoyi.system.service.IIpParseService;
import org.quartz.DisallowConcurrentExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component("ipParseTask")
@DisallowConcurrentExecution
public class ScheduledTask {
    
    @Autowired
    private IIpParseService ipParseService;

    private static final Logger log = LoggerFactory.getLogger(ScheduledTask.class);

    @PostConstruct
    public void init() {
        log.info("=== 定时任务初始化 ===");
        log.info("1. parseNewIpRecords - 每天凌晨2点执行");
        log.info("2. checkNewRecords - 每30分钟执行");
        log.info("====================");
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void parseNewIpRecords() {
        log.info("开始执行每日IP解析任务...");
        ipParseService.parseIpForNewRecords();
        log.info("每日IP解析任务完成");
    }

    @Scheduled(cron = "0 */30 * * * ?")
    public void checkNewRecords() {
        log.info("开始执行30分钟IP解析检查...");
        ipParseService.parseIpForNewRecords();
        log.info("30分钟IP解析检查完成");
    }
}