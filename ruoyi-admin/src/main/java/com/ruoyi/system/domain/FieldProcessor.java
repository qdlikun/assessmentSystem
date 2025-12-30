package com.ruoyi.system.domain;

import java.util.Map;

public class FieldProcessor {
    private Long id;
    private String processorType;
    private String processorClass;
    private String  config;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProcessorType() {
        return processorType;
    }

    public void setProcessorType(String processorType) {
        this.processorType = processorType;
    }

    public String getProcessorClass() {
        return processorClass;
    }

    public void setProcessorClass(String processorClass) {
        this.processorClass = processorClass;
    }

    public String  getConfig() {
        return config;
    }

    public void setConfig(String  config) {
        this.config = config;
    }
}