package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.PersonArchive;
import com.ruoyi.system.domain.PersonRating;
import com.ruoyi.system.mapper.PersonAnalysisMapper;
import com.ruoyi.system.mapper.PersonArchiveMapper;
import com.ruoyi.system.service.PersonRatingService;
import org.apache.velocity.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PersonRatingServiceImpl implements PersonRatingService {

    @Autowired
    private PersonAnalysisMapper personAnalysisMapper;
    @Autowired
    private PersonArchiveMapper personMapper;

    @Override
    public PersonRating getPersonRating(Long personId) {
        // 获取基础信息
        PersonArchive baseInfo = personMapper.selectPersonArchiveById(personId);
        if (baseInfo == null) {
            throw new ResourceNotFoundException("人员不存在");
        }

        // 计算各维度分数
        int identityScore = calculateIdentityScore(personId, baseInfo);
        int behaviorScore = calculateBehaviorScore(personId);
        int socialScore = calculateSocialScore(personId);
        int trajectoryScore = calculateTrajectoryScore(personId);
        int economicScore = calculateEconomicScore(personId);

        // 计算总分和评级
        double totalScore = identityScore * 0.2 + behaviorScore * 0.3 +
                socialScore * 0.25 + trajectoryScore * 0.15 +
                economicScore * 0.1;

        String riskLevel = calculateRiskLevel(totalScore);
        String tags = generatePersonTags(personId);

        // 构建返回对象
        PersonRating rating = new PersonRating();
        rating.setPersonId(personId);
        rating.setName(baseInfo.getName());
        rating.setIdCard(baseInfo.getIdCard());
        rating.setRiskLevel(riskLevel);
        rating.setPersonTags(tags);
        rating.setIdentityScore(identityScore);
        rating.setBehaviorScore(behaviorScore);
        rating.setSocialScore(socialScore);
        rating.setTrajectoryScore(trajectoryScore);
        rating.setEconomicScore(economicScore);
        rating.setTotalScore(totalScore);

        // 设置详细指标
        rating.setViolationCount(personAnalysisMapper.countViolations(personId));
        rating.setEntryExitCount(personAnalysisMapper.countEntryExit(personId));
        rating.setCompanyCount(personAnalysisMapper.countCompanies(personId));
        rating.setVehicleCount(personAnalysisMapper.countVehicles(personId));

        return rating;
    }

    private int calculateIdentityScore(Long personId, PersonArchive baseInfo) {
        int score = 60; // 基础分

        // 信息一致性检查
        if (personAnalysisMapper.checkDriverLicenseConsistency(personId) > 0) {
            score += 10;
        }

        // 联系方式数量
        int phoneCount = personAnalysisMapper.countPhones(personId);
        if (phoneCount >= 2) score += 5;

        // 婚姻状态
        if ("已婚".equals(baseInfo.getMaritalStatus())) {
            score += 5;
        }

        return Math.min(score, 100);
    }

    private int calculateBehaviorScore(Long personId) {
        int score = 0;

        // 违章记录
        int violationCount = personAnalysisMapper.countViolations(personId);
        score += Math.min(violationCount * 5, 30);

        // 出入境次数
        int entryExitCount = personAnalysisMapper.countEntryExit(personId);
        if (entryExitCount > 5) score += 15;

        // 住宿频率
        int recentHotelStays = personAnalysisMapper.countRecentHotelStays(personId, 30);
        if (recentHotelStays > 3) score += 20;

        // 轨迹频率
        int recentTrajectories = personAnalysisMapper.countRecentTrajectories(personId, 90);
        score += Math.min(recentTrajectories / 10, 25);

        return Math.min(score, 100);
    }

    private int calculateSocialScore(Long personId) {
        int score = 0;

        // 公司关联
        int companyCount = personAnalysisMapper.countCompanies(personId);
        score += Math.min(companyCount * 8, 30);

        // 婚姻关系
        int marriageCount = personAnalysisMapper.countMarriages(personId);
        score += Math.min(marriageCount * 10, 20);

        // 通讯网络
        score += personAnalysisMapper.countPhones(personId) * 3;

        // 车辆资产
        score += personAnalysisMapper.countVehicles(personId) * 5;

        return Math.min(score, 100);
    }

    private int calculateTrajectoryScore(Long personId) {
        int score = 0;

        // 活动范围广度
        int regionCount = personAnalysisMapper.countRecentHotelStays(personId, 365);
        score += Math.min(regionCount * 10, 40);

        // 航班频繁度
        int flightCount = personAnalysisMapper.countRecentFlights(personId, 180);
        score += Math.min(flightCount * 6, 30);

        // 轨迹时间异常（夜间活动）
        int nightActivities = personAnalysisMapper.countNightActivities(personId);
        score += nightActivities * 3;

        return Math.min(score, 100);
    }

    private int calculateEconomicScore(Long personId) {
        int score = 0;

        // 车辆资产
        score += personAnalysisMapper.countVehicles(personId) * 15;

        // 公司关联
        score += personAnalysisMapper.countCompanies(personId) * 10;

        // 住宿消费水平
//        Double avgRoomRate = personAnalysisMapper.avgRoomRate(personId);
//        if (avgRoomRate != null) {
//            score += (int) (avgRoomRate / 10);
//        }

        return Math.min(score, 100);
    }

    private String calculateRiskLevel(double totalScore) {
        if (totalScore >= 80) return "高危关注";
        if (totalScore >= 60) return "中度关注";
        if (totalScore >= 40) return "一般关注";
        if (totalScore >= 20) return "低度关注";
        return "正常人员";
    }

    private String generatePersonTags(Long personId) {
        List<String> tags = new ArrayList<>();

        // 行为特征标签
        if (personAnalysisMapper.countViolations(personId) > 3) {
            tags.add("交通违规频繁");
        }

        if (personAnalysisMapper.countEntryExit(personId) > 5) {
            tags.add("跨境活动频繁");
        }

        // 资产特征标签
        if (personAnalysisMapper.countVehicles(personId) > 0) {
            tags.add("有车一族");
        }

        if (personAnalysisMapper.countCompanies(personId) > 0) {
            tags.add("企业关联");
        }

        // 轨迹特征标签
        int activeDays = personAnalysisMapper.countRecentTrajectories(personId, 30);
        if (activeDays > 10) {
            tags.add("活动频繁");
        }

        return tags.isEmpty() ? "行为正常" : String.join(",", tags);
    }
}