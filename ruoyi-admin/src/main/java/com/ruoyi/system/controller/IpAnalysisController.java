package com.ruoyi.system.controller;

import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.system.domain.AccountLoginLog;
import com.ruoyi.system.domain.vo.*;
import com.ruoyi.system.service.IIpAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

import static com.ruoyi.common.utils.PageUtils.startPage;

// com.ruoyi.system.controller.IpAnalysisController
@RestController
@RequestMapping("/analysis/ip")
public class IpAnalysisController extends BaseController {

    @Autowired
    private IIpAnalysisService ipAnalysisService;

    /**
     * 获取IP分析概览数据
     */
    @GetMapping("/overview")
    public AjaxResult getIpOverview(@RequestParam(required = false) String userId,
                                    @RequestParam(required = false) String accountId,
                                    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
                                    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        IpOverviewVO overview = ipAnalysisService.getIpOverview(userId, accountId, startTime, endTime);
        return AjaxResult.success(overview);
    }
    // 地域分布数据
    @GetMapping("/geoDistribution")
    public AjaxResult getGeoDistribution(@RequestParam(required = false) String userId,
                                         @RequestParam(required = false) String accountId,
                                         @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
                                         @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        List<GeoDistributionVO> distribution = ipAnalysisService.getGeoDistribution(userId, accountId, startTime, endTime);
        return AjaxResult.success(distribution);
    }

    /**
     * 获取IP关联分析数据
     */
    @GetMapping("/associations")
    public AjaxResult getIpAssociations(@RequestParam(required = false) String userId,
                                        @RequestParam String accountId,
                                        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
                                        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime,
                                        @RequestParam(required = false, defaultValue = "2") Integer minSharedAccounts) {
        List<IpAssociationVO> associations = ipAnalysisService.getIpAssociations(userId, accountId, startTime, endTime, minSharedAccounts);
        return AjaxResult.success(associations);
    }

    /**
     * 获取共享账户详情
     */
    @GetMapping("/sharedAccounts")
    public AjaxResult getSharedAccountDetails(@RequestParam String ipAddress,
                                              @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
                                              @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        List<SharedAccountDetailVO> details = ipAnalysisService.getSharedAccountDetails(ipAddress, startTime, endTime);
        return AjaxResult.success(details);
    }

    /**
     * 获取风险IP列表
     */
    @GetMapping("/riskIps")
    public AjaxResult getRiskIps(@RequestParam(required = false) String  userId,
                                 @RequestParam(required = false) String accountId,
                                 @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
                                 @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        List<RiskIpVO> riskIps = ipAnalysisService.getRiskIps(userId, accountId, startTime, endTime);
        return AjaxResult.success(riskIps);
    }

    /**
     * 获取IP分析明细数据
     */
    @GetMapping("/details")
    public TableDataInfo getIpDetails(@RequestParam(required = false) String  userId,
                                      @RequestParam(required = false) String accountId,
                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime
                                      ) {

        PageDomain pageDomain = TableSupport.buildPageRequest();
        logger.info("分页参数 - pageNum: {}, pageSize: {}",
                pageDomain.getPageNum(), pageDomain.getPageSize());
        startPage();

        // 调用服务层获取数据
        List<AccountLoginLog> list = ipAnalysisService.getIpDetails(userId, accountId, startTime, endTime);

        // 返回分页数据
        return getDataTable(list);
    }
}