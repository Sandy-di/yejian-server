package com.yejian.common.tbaas.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 腾讯云 TBaaS 区块链存证配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "yejian.tbaas")
public class TbaasConfig {

    /** TBaaS 服务地址 */
    private String endpoint = "https://tbaas.tencentcloudapi.com";

    /** 腾讯云 SecretId */
    private String secretId;

    /** 腾讯云 SecretKey */
    private String secretKey;

    /** 区块链网络 ID */
    private String clusterId;

    /** 通道名称 */
    private String channelName;

    /** 智能合约名称 */
    private String chaincodeName;

    /** 组织名称 */
    private String groupName;
}
