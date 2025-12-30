package com.ruoyi.system.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.ruoyi.system.domain.FieldProcessor;
import com.ruoyi.system.mapper.FieldProcessorMapper;
import com.ruoyi.system.processor.FieldValueProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ProcessorFactory {

    private static final Logger log = LoggerFactory.getLogger(ProcessorFactory.class);

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private FieldProcessorMapper fieldProcessorMapper;

    private final Map<String, FieldValueProcessor> processorMap = new HashMap<>();
    private final Map<String, Map<String, Object>> configMap = new HashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        // 加载所有处理器配置
        List<FieldProcessor> configs = fieldProcessorMapper.selectAll();
        for (FieldProcessor config : configs) {
            String processorType = config.getProcessorType();
            String processorClass = config.getProcessorClass();

            try {
                // 解析配置
                Map<String, Object> configObj = parseConfig(config.getConfig());
                configMap.put(processorType, configObj);

                // 获取处理器实例
                FieldValueProcessor processor = (FieldValueProcessor) applicationContext.getBean(Class.forName(processorClass));
                processorMap.put(processorType, processor);
            } catch (Exception e) {
                log.error("加载处理器失败: {}", processorType, e);
            }
        }
    }

    private Map<String, Object> parseConfig(String configJson) {
        if (configJson == null || configJson.trim().isEmpty()) {
            return Collections.emptyMap();
        }

        try {
            return objectMapper.readValue(configJson, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("解析处理器配置失败: {}", configJson, e);
            return Collections.emptyMap();
        }
    }

    public Object process(String processorType, String value) {
        FieldValueProcessor processor = processorMap.get(processorType);
        Map<String, Object> config = configMap.get(processorType);

        if (processor == null) {
            // 默认使用字符串处理器
            processor = processorMap.get("String");
        }

        if (config == null) {
            config = Collections.emptyMap();
        }

        return processor.process(value, config);
    }
}