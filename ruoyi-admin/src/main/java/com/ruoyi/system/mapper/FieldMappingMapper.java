package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.FieldMapping;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface FieldMappingMapper {
    /**
     * 根据平台类型查询映射配置
     * @param platform 平台类型
     * @return 映射配置列表
     */
    List<FieldMapping> selectByPlatform(String platform);

    /**
     * 根据导入类型和平台类型查询映射配置
     * @param importType 导入类型 (flow/account/person)
     * @param platform 平台类型 (ALIPAY/WECHAT/BANK)
     * @return 映射配置列表
     */
    List<FieldMapping> selectByTypeAndPlatform(
            @Param("importType") String importType,
            @Param("platform") String platform);
}