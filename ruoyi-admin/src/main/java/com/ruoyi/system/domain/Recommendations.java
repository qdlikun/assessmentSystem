package com.ruoyi.system.domain;

import java.util.List;

public class Recommendations {
    private List<String> immediateActions;   // 立即采取的措施
    private List<String> shortTermActions;   // 短期措施
    private List<String> mediumTermActions;  // 中长期措施
    private List<String> reportingActions;    // 报告与报备措施
    
    // Getters and Setters
    public List<String> getImmediateActions() { return immediateActions; }
    public void setImmediateActions(List<String> immediateActions) { this.immediateActions = immediateActions; }
    public List<String> getShortTermActions() { return shortTermActions; }
    public void setShortTermActions(List<String> shortTermActions) { this.shortTermActions = shortTermActions; }
    public List<String> getMediumTermActions() { return mediumTermActions; }
    public void setMediumTermActions(List<String> mediumTermActions) { this.mediumTermActions = mediumTermActions; }
    public List<String> getReportingActions() { return reportingActions; }
    public void setReportingActions(List<String> reportingActions) { this.reportingActions = reportingActions; }
}