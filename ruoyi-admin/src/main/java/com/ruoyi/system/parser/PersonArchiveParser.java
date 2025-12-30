package com.ruoyi.system.parser;

import com.ruoyi.system.domain.PersonArchive;
import com.ruoyi.system.domain.PersonPhones;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 人员电子档案解析工具类
 */
public class PersonArchiveParser {

    // 预定义属性顺序（按文件出现顺序）
    private static final List<String> PROPERTY_KEYS = Arrays.asList(
        "姓名", "性别", "身份证号码", "民族", "出生日期", "婚姻状况", 
        "生肖", "星座", "别名绰号", "曾用名", "身高", "血型", 
        "最高学历", "政治面貌", "职业", "从业单位", "兵役状况", 
        "体貌特征描述", "出生地区划", "籍贯", "户籍地区划", 
        "户籍地址", "其它地址", "电话号码", "行为标签"
    );

    /**
     * 解析人员电子档案文本
     * @param text 原始文本数据
     * @return 解析后的人员对象
     */
    public static PersonArchive parse(String text) {
        Map<String, String> dataMap = parseKeyValueText(text);
        return mapToPerson(dataMap);
    }

    /**
     * 解析键值对文本
     */
    private static Map<String, String> parseKeyValueText(String text) {
        Map<String, String> result = new LinkedHashMap<>();
        int currentIndex = 0;

        for (int i = 0; i < PROPERTY_KEYS.size(); i++) {
            String key = PROPERTY_KEYS.get(i);
            String nextKey = (i < PROPERTY_KEYS.size() - 1) ? PROPERTY_KEYS.get(i + 1) : null;
            
            String keyMarker = key + ":";
            int keyStart = text.indexOf(keyMarker, currentIndex);
            
            if (keyStart < 0) continue; // 未找到当前key
            
            int valueStart = keyStart + keyMarker.length();
            int valueEnd;
            
            if (nextKey != null) {
                String nextKeyMarker = nextKey + ":";
                valueEnd = text.indexOf(nextKeyMarker, valueStart);
                if (valueEnd < 0) valueEnd = text.length();
            } else {
                valueEnd = text.length();
            }
            
            String value = text.substring(valueStart, valueEnd).trim();
            result.put(key, value);
            currentIndex = valueEnd;
        }
        
        return result;
    }

    /**
     * 将Map数据转换为PersonArchive对象
     */
    private static PersonArchive mapToPerson(Map<String, String> dataMap) {
        PersonArchive person = new PersonArchive();
        
        // 基础字段映射
        person.setName(dataMap.get("姓名"));
        person.setGender(parseGender(dataMap.get("性别")));
        person.setIdCard(dataMap.get("身份证号码"));
        person.setEthnicity(dataMap.get("民族"));
        person.setBirthDate(parseDate(dataMap.get("出生日期")));
        person.setMaritalStatus(dataMap.get("婚姻状况"));
        person.setZodiac(dataMap.get("生肖"));
        person.setConstellation(dataMap.get("星座"));
        person.setAlias(dataMap.get("别名绰号"));
        person.setFormerName(dataMap.get("曾用名"));
        person.setHeight(parseInt(dataMap.get("身高")));
        person.setBloodType(dataMap.get("血型"));
        person.setHighestEducation(dataMap.get("最高学历"));
        person.setPoliticalStatus(dataMap.get("政治面貌"));
        person.setOccupation(dataMap.get("职业"));
        person.setEmployer(dataMap.get("从业单位"));
        person.setMilitaryService(dataMap.get("兵役状况"));
        person.setPhysicalDescription(dataMap.get("体貌特征描述"));
        person.setBirthRegion(dataMap.get("出生地区划"));
        person.setNativePlace(dataMap.get("籍贯"));
        person.setHouseholdRegion(dataMap.get("户籍地区划"));
        person.setHouseholdAddress(dataMap.get("户籍地址"));
        person.setOtherAddresses(dataMap.get("其它地址"));
        person.setBehaviorTags(dataMap.get("行为标签"));
        
        // 特殊字段处理
        //person.setPhones(parsePhones(dataMap.get("电话号码")));
        
        return person;
    }

    /**
     * 解析电话号码（多值字段）
     */
    private static List<PersonPhones> parsePhones(String phoneStr) {
        List<PersonPhones> phones = new ArrayList<>();
        if (phoneStr == null || phoneStr.isEmpty()) return phones;
        
        // 拆分多个号码（分号分隔）
        String[] phoneItems = phoneStr.split(";\\s*");
        Pattern pattern = Pattern.compile("(\\d+?)\\((.*?)\\)");
        
        for (String item : phoneItems) {
            if (item.trim().isEmpty()) continue;
            
            Matcher matcher = pattern.matcher(item);
            if (matcher.find()) {
                PersonPhones phone = new PersonPhones();
                phone.setPhoneNumber(matcher.group(1));
                phone.setContext(matcher.group(2));
                phones.add(phone);
            } else {
                // 无备注的电话号码
                PersonPhones phone = new PersonPhones();
                phone.setPhoneNumber(item.trim());
                phones.add(phone);
            }
        }
        return phones;
    }

    // ========== 辅助转换方法 ==========
    
    private static Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            // 尝试不同日期格式
            if (dateStr.matches("\\d{8}")) {
                return new SimpleDateFormat("yyyyMMdd").parse(dateStr);
            } else if (dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
            }
        } catch (ParseException e) {
            // 记录日志或处理异常
        }
        return null;
    }
    
    private static Integer parseInt(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return Integer.parseInt(value.replaceAll("[^\\d]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private static String parseGender(String gender) {
        if (gender == null) return null;
        if (gender.contains("男")) return "男";
        if (gender.contains("女")) return "女";
        return gender;
    }
}