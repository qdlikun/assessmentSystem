package com.ruoyi.system.parser;

import com.ruoyi.system.domain.FieldMapping;
import com.ruoyi.system.mapper.ParserConfigMapper;
import com.ruoyi.system.parser.impl.AlipayParser;
//import com.ruoyi.system.parser.impl.BankParser;
//import com.ruoyi.system.parser.impl.WechatParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;

@Component
public class ParserFactory {
    private static final Logger log = LoggerFactory.getLogger(ParserFactory.class);

    @Autowired
    private AlipayParser alipayParser;



    @Autowired
    private ParserConfigMapper parserConfigMapper;

    @PostConstruct
    public void init() {
        log.info("ParserFactory 初始化完成");
        log.info("支付宝解析器: {}", alipayParser != null ? "已注入" : "未注入");
        //log.info("微信解析器: {}", wechatParser != null ? "已注入" : "未注入");
        //log.info("银行解析器: {}", bankParser != null ? "已注入" : "未注入");
        log.info("映射配置Mapper: {}", parserConfigMapper != null ? "已注入" : "未注入");
    }

    public IFileParser getParser(String platform) {
        if (platform == null) {
            throw new IllegalArgumentException("平台类型不能为空");
        }

        String platformUpper = platform.toUpperCase();
        log.debug("获取解析器，平台: {}", platformUpper);

        switch (platformUpper) {
            case "ALIPAY":
                if (alipayParser == null) {
                    throw new IllegalStateException("支付宝解析器未初始化");
                }
                log.debug("返回支付宝解析器");
                return alipayParser;
//            case "WECHAT":
//                if (wechatParser == null) {
//                    throw new IllegalStateException("微信解析器未初始化");
//                }
//                log.debug("返回微信解析器");
//                return wechatParser;
//            case "BANK":
//                if (bankParser == null) {
//                    throw new IllegalStateException("银行解析器未初始化");
//                }
//                log.debug("返回银行解析器");
//                return bankParser;
            default:
                log.error("不支持的平台类型: {}", platform);
                throw new IllegalArgumentException("不支持的平台类型: " + platform);
        }
    }

    public String detectPlatform(String fileName) {
        if (fileName == null) {
            return "ALIPAY"; // 默认
        }

        fileName = fileName.toLowerCase();
        if (fileName.contains("alipay") || fileName.contains("支付宝")) {
            return "ALIPAY";
        } else if (fileName.contains("wechat") || fileName.contains("微信")) {
            return "WECHAT";
        } else if (fileName.contains("bank") || fileName.contains("银行")) {
            return "BANK";
        } else {
            return "ALIPAY"; // 默认
        }
    }

    public List<FieldMapping> getMappings(String platform) {
        return parserConfigMapper.selectByPlatform(platform);
    }
}