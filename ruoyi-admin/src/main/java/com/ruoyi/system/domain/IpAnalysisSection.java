package com.ruoyi.system.domain;

import com.ruoyi.system.domain.vo.IpAssociationVO;
import com.ruoyi.system.domain.vo.IpOverviewVO;
import com.ruoyi.system.domain.vo.RiskIpVO;

import java.util.List;

// IP分析部分数据结构
public class IpAnalysisSection {
    private IpOverviewVO overview;
    private List<RiskIpVO> riskIps;
    private List<IpAssociationVO> ipAssociations;

    // Getters and Setters
    public IpOverviewVO getOverview() { return overview; }
    public void setOverview(IpOverviewVO overview) { this.overview = overview; }
    public List<RiskIpVO> getRiskIps() { return riskIps; }
    public void setRiskIps(List<RiskIpVO> riskIps) { this.riskIps = riskIps; }
    public List<IpAssociationVO> getIpAssociations() { return ipAssociations; }
    public void setIpAssociations(List<IpAssociationVO> ipAssociations) { this.ipAssociations = ipAssociations; }
}
