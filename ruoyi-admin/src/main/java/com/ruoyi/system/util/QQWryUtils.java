package com.ruoyi.system.util;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 纯真IP库解析工具
 */
@Component
public class QQWryUtils {

    private static final int INDEX_RECORD_LENGTH = 7;
    private static final byte REDIRECT_MODE_1 = 0x01;
    private static final byte REDIRECT_MODE_2 = 0x02;

    private byte[] data;
    private int indexStart;
    private int indexEnd;

    // 单例模式
    private static QQWryUtils instance;

    // IP解析结果缓存
    private static final Map<String, Map<String, String>> ipCache = new ConcurrentHashMap<>();
    private static final long CACHE_EXPIRE_TIME = 24 * 60 * 60 * 1000; // 24小时缓存

    public static synchronized QQWryUtils getInstance() {
        if (instance == null) {
            instance = new QQWryUtils();
        }
        return instance;
    }

    private QQWryUtils() {
        try {
            // 从classpath加载纯真IP库文件
            ClassPathResource resource = new ClassPathResource("ipdata/qqwry.dat");
            InputStream inputStream = resource.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            data = out.toByteArray();
            inputStream.close();
            out.close();

            // 读取索引区范围
            indexStart = readInt32(0);
            indexEnd = readInt32(4);
        } catch (IOException e) {
            throw new RuntimeException("加载纯真IP库失败", e);
        }
    }

    /**
     * 解析IP地址
     * @param ip IP地址字符串
     * @return 解析结果 {country: 国家, region: 地区, city: 城市, isp: 运营商}
     */
    public Map<String, String> parseIP(String ip) {
        // 检查缓存
        if (ipCache.containsKey(ip)) {
            return ipCache.get(ip);
        }

        Map<String, String> result = new HashMap<>();
        result.put("country", "未知");
        result.put("region", "未知");
        result.put("city", "未知");
        result.put("isp", "未知");

        try {
            byte[] ipBytes = ipToBytes(ip);
            int ipInt = bytesToInt(ipBytes);
            int offset = findIndexOffset(ipInt);

            if (offset != -1) {
                readLocation(offset + 4, result);
            }

            // 解析运营商信息
            parseISP(result);

            // 缓存结果
            ipCache.put(ip, result);
        } catch (Exception e) {
            // 解析失败时返回默认值
        }
        return result;
    }

    /**
     * 解析运营商信息
     */
    private void parseISP(Map<String, String> result) {
        String area = result.get("area");
        if (area == null) return;

        if (area.contains("电信")) {
            result.put("isp", "中国电信");
        } else if (area.contains("联通")) {
            result.put("isp", "中国联通");
        } else if (area.contains("移动")) {
            result.put("isp", "中国移动");
        } else if (area.contains("铁通")) {
            result.put("isp", "中国铁通");
        } else if (area.contains("教育网")) {
            result.put("isp", "教育网");
        } else if (area.contains("广电")) {
            result.put("isp", "广电网络");
        } else if (area.contains("长城宽带")) {
            result.put("isp", "长城宽带");
        } else {
            result.put("isp", "其他");
        }
    }

    /**
     * 查找IP在索引区的偏移量
     */
    private int findIndexOffset(int ip) {
        int left = 0;
        int right = (indexEnd - indexStart) / INDEX_RECORD_LENGTH;
        int mid;
        int currentIp;

        while (left <= right) {
            mid = (left + right) / 2;
            int offset = indexStart + mid * INDEX_RECORD_LENGTH;
            currentIp = readInt32(offset);

            if (ip < currentIp) {
                right = mid - 1;
            } else {
                int nextIp = readInt32(offset + INDEX_RECORD_LENGTH);
                if (ip > nextIp) {
                    left = mid + 1;
                } else {
                    return readInt24(offset + 4);
                }
            }
        }
        return -1;
    }

    /**
     * 读取地理位置信息
     */
    private void readLocation(int offset, Map<String, String> result) {
        byte flag = data[offset];

        // 模式1重定向
        if (flag == REDIRECT_MODE_1) {
            int redirectOffset = readInt24(offset + 1);
            flag = data[redirectOffset];
            if (flag == REDIRECT_MODE_2) {
                readMode2Location(redirectOffset + 1, result);
            } else {
                readStringLocation(redirectOffset, result);
            }
        }
        // 模式2重定向
        else if (flag == REDIRECT_MODE_2) {
            readMode2Location(offset + 1, result);
        }
        // 直接读取字符串
        else {
            readStringLocation(offset, result);
        }
    }

    /**
     * 读取模式2重定向的地理位置
     */
    private void readMode2Location(int offset, Map<String, String> result) {
        int countryOffset = readInt24(offset);
        String country = readString(countryOffset);
        result.put("country", country);

        // 读取地区信息
        int areaOffset = offset + 4;
        if (areaOffset < data.length) {
            result.put("area", readArea(areaOffset));
        }
    }

    /**
     * 读取字符串形式的地理位置
     */
    private void readStringLocation(int offset, Map<String, String> result) {
        String country = readString(offset);
        result.put("country", country);

        // 读取地区信息
        int areaOffset = offset + country.getBytes().length + 1;
        if (areaOffset < data.length) {
            result.put("area", readArea(areaOffset));
        }
    }

    /**
     * 读取地区信息
     */
    private String readArea(int offset) {
        if (offset >= data.length) return "";

        byte flag = data[offset];
        if (flag == REDIRECT_MODE_1 || flag == REDIRECT_MODE_2) {
            int areaOffset = readInt24(offset + 1);
            if (areaOffset == 0) return "";
            return readString(areaOffset);
        }
        return readString(offset);
    }

    /**
     * 读取字符串（以0x00结尾）
     */
    private String readString(int offset) {
        if (offset < 0 || offset >= data.length) return "";

        int end = offset;
        while (end < data.length && data[end] != 0) {
            end++;
        }

        try {
            return new String(data, offset, end - offset, "GBK");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    /**
     * 读取3字节整数
     */
    private int readInt24(int offset) {
        return ((data[offset] & 0xFF) |
                ((data[offset + 1] & 0xFF) << 8) |
                ((data[offset + 2] & 0xFF) << 16));
    }

    /**
     * 读取4字节整数
     */
    private int readInt32(int offset) {
        return ((data[offset] & 0xFF) |
                ((data[offset + 1] & 0xFF) << 8) |
                ((data[offset + 2] & 0xFF) << 16) |
                ((data[offset + 3] & 0xFF) << 24));
    }

    /**
     * IP地址转字节数组
     */
    private byte[] ipToBytes(String ip) {
        String[] segments = ip.split("\\.");
        byte[] bytes = new byte[4];
        for (int i = 0; i < 4; i++) {
            bytes[i] = (byte) Integer.parseInt(segments[i]);
        }
        return bytes;
    }

    /**
     * 字节数组转整数
     */
    private int bytesToInt(byte[] bytes) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        return buffer.getInt();
    }

    /**
     * 清理过期缓存
     */
    public void cleanCache() {
        // 实际实现需要记录缓存时间
        // 这里简单清理所有缓存
        ipCache.clear();
    }

    /**
     * 更新IP库
     */
    public void updateDatabase(InputStream newDataStream) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = newDataStream.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        data = out.toByteArray();
        out.close();

        // 重新初始化索引
        indexStart = readInt32(0);
        indexEnd = readInt32(4);

        // 清理缓存
        cleanCache();
    }
}