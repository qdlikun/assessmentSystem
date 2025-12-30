package com.ruoyi.system.parser;
import java.io.InputStream;
import java.util.List;

public interface IFileFormatParser {
    List<String[]> parse(InputStream is) throws Exception;
    /**
     * 解析单行数据
     */
    String[] parseLine(String line);
}
