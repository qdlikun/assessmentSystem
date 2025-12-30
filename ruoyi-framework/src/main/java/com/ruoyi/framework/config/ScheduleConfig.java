package com.ruoyi.framework.config;  // 根据您选择的包路径调整

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

import java.util.concurrent.Executor;

/**
 * 定时任务配置
 */
@Configuration
public class ScheduleConfig implements SchedulingConfigurer {

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        taskRegistrar.setScheduler(taskScheduler());
    }

    /**
     * 定时任务线程池配置
     */
    @Bean(destroyMethod = "shutdown")
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        // 设置线程池大小
        scheduler.setPoolSize(10);
        // 设置线程名前缀
        scheduler.setThreadNamePrefix("schedule-task-");
        // 设置等待所有任务完成后关闭
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        // 设置关闭等待时间（秒）
        scheduler.setAwaitTerminationSeconds(60);
        // 设置拒绝策略（由调用线程执行）
        scheduler.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        
        scheduler.initialize();
        return scheduler;
    }
    
    /**
     * 异常处理器（可选）
     */
    @Bean
    public TaskScheduler taskScheduler(ThreadPoolTaskScheduler scheduler) {
        scheduler.setErrorHandler(throwable -> {
            // 自定义异常处理逻辑
            System.err.println("定时任务执行异常: " + throwable.getMessage());
            throwable.printStackTrace();
        });
        return scheduler;
    }
}