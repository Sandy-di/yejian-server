package com.yejian.common.wx.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信小程序配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "yejian.wx")
public class WxMiniappProperties {

    /** 小程序 appId */
    private String appId;

    /** 小程序 appSecret */
    private String appSecret;

    /** 微信支付商户号 */
    private String mchId;

    /** 微信支付商户密钥 */
    private String mchKey;

    /** 微信支付证书序列号 */
    private String mchSerialNo;

    /** 微信支付 API v3 密钥 */
    private String apiV3Key;

    /** 商户私钥文件路径（PEM 格式） */
    private String privateKeyPath;

    /** 微信支付回调地址 */
    private String notifyUrl;

    /** 微信支付退款回调地址 */
    private String refundNotifyUrl;

    /** 订阅消息模板ID列表 */
    private java.util.Map<String, String> templates;
}
