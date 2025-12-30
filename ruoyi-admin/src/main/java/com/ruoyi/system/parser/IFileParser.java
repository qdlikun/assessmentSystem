package com.ruoyi.system.parser;

import com.ruoyi.system.domain.FundFlow;
import com.ruoyi.system.domain.FieldMapping;
import java.io.InputStream;
import java.util.List;

public interface IFileParser {
    //List<FundFlow> parse(InputStream is, String platform, List<FieldMapping> mappings);
    List<FundFlow> parse(InputStream is, String platform, String fileFormat, List<FieldMapping> mappings);
}