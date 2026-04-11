package com.yejian.common.wx.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yejian.common.wx.config.WxMiniappProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;

/**
 * 微信支付 JSAPI 服务
 * 基于 API v3（微信支付新版）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxPayService {

    private final WxMiniappProperties props;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 创建 JSAPI 预支付订单，返回前端调起支付所需参数
     *
     * @param openid    用户 openid
     * @param orderNo   商户订单号
     * @param amount    金额（分）
     * @param description 商品描述
     * @return 前端调起支付所需的 5 个参数
     */
    public WxPayParams createJsapiOrder(String openid, String orderNo, int amount, String description) {
        try {
            String url = "https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi";

            Map<String, Object> body = new HashMap<>();
            body.put("appid", props.getAppId());
            body.put("mchid", props.getMchId());
            body.put("description", description);
            body.put("out_trade_no", orderNo);
            body.put("notify_url", props.getNotifyUrl());

            Map<String, Object> amountMap = new HashMap<>();
            amountMap.put("total", amount);
            amountMap.put("currency", "CNY");
            body.put("amount", amountMap);

            Map<String, Object> payer = new HashMap<>();
            payer.put("openid", openid);
            body.put("payer", payer);

            String jsonBody = objectMapper.writeValueAsString(body);
            String authorization = buildAuthorization("POST", "/v3/pay/transactions/jsapi", jsonBody);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("Authorization", authorization);
            headers.set("Content-Type", "application/json");
            headers.set("Accept", "application/json");

            org.springframework.http.HttpEntity<String> entity =
                    new org.springframework.http.HttpEntity<>(jsonBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());
            String prepayId = json.get("prepay_id").asText();

            // 生成前端调起支付参数
            return buildPayParams(prepayId);
        } catch (Exception e) {
            log.error("创建微信支付订单异常: orderNo={}", orderNo, e);
            throw new RuntimeException("创建支付订单失败", e);
        }
    }

    /**
     * 查询订单状态
     */
    public JsonNode queryOrder(String orderNo) {
        try {
            String url = String.format(
                    "https://api.mch.weixin.qq.com/v3/pay/transactions/out-trade-no/%s?mchid=%s",
                    orderNo, props.getMchId());
            String authorization = buildAuthorization("GET",
                    "/v3/pay/transactions/out-trade-no/" + orderNo + "?mchid=" + props.getMchId(), "");
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("Authorization", authorization);
            headers.set("Accept", "application/json");

            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    url, org.springframework.http.HttpMethod.GET, entity, String.class);
            return objectMapper.readTree(response.getBody());
        } catch (Exception e) {
            log.error("查询微信支付订单异常: orderNo={}", orderNo, e);
            throw new RuntimeException("查询支付订单失败", e);
        }
    }

    /**
     * 申请退款
     */
    public boolean refund(String orderNo, String refundNo, int totalAmount, int refundAmount, String reason) {
        try {
            String url = "https://api.mch.weixin.qq.com/v3/refund/domestic/refunds";

            Map<String, Object> body = new HashMap<>();
            body.put("out_trade_no", orderNo);
            body.put("out_refund_no", refundNo);
            body.put("reason", reason);
            body.put("notify_url", props.getRefundNotifyUrl());

            Map<String, Object> amountMap = new HashMap<>();
            amountMap.put("refund", refundAmount);
            amountMap.put("total", totalAmount);
            amountMap.put("currency", "CNY");
            body.put("amount", amountMap);

            String jsonBody = objectMapper.writeValueAsString(body);
            String authorization = buildAuthorization("POST", "/v3/refund/domestic/refunds", jsonBody);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("Authorization", authorization);
            headers.set("Content-Type", "application/json");

            org.springframework.http.HttpEntity<String> entity =
                    new org.springframework.http.HttpEntity<>(jsonBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());
            return "PROCESSING".equals(json.get("status").asText()) || "SUCCESS".equals(json.get("status").asText());
        } catch (Exception e) {
            log.error("微信退款异常: orderNo={}", orderNo, e);
            throw new RuntimeException("申请退款失败", e);
        }
    }

    // ========== 私有方法 ==========

    /**
     * 构建前端调起支付参数
     */
    private WxPayParams buildPayParams(String prepayId) {
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = UUID.randomUUID().toString().replace("-", "");
        String packageStr = "prepay_id=" + prepayId;

        // 签名
        String signMessage = props.getAppId() + "\n" + timeStamp + "\n" + nonceStr + "\n" + packageStr + "\n";
        String paySign = signWithPrivateKey(signMessage);

        return new WxPayParams(props.getAppId(), timeStamp, nonceStr, packageStr, paySign);
    }

    /**
     * 构建 API v3 Authorization 头
     */
    private String buildAuthorization(String method, String urlPath, String body) {
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = UUID.randomUUID().toString().replace("-", "");
        String signContent = method + "\n" + urlPath + "\n" + timeStamp + "\n" + nonceStr + "\n" + body + "\n";
        String signature = signWithPrivateKey(signContent);

        return "WECHATPAY2-SHA256-RSA2048 " +
                "mchid=\"" + props.getMchId() + "\"," +
                "nonce_str=\"" + nonceStr + "\"," +
                "timestamp=\"" + timeStamp + "\"," +
                "serial_no=\"" + props.getMchSerialNo() + "\"," +
                "signature=\"" + signature + "\"";
    }

    /**
     * SHA256withRSA 签名
     * 从 PEM 文件加载商户私钥
     */
    private String signWithPrivateKey(String message) {
        try {
            PrivateKey privateKey = loadPrivateKey();
            Signature sign = Signature.getInstance("SHA256withRSA");
            sign.initSign(privateKey);
            sign.update(message.getBytes());
            return Base64.getEncoder().encodeToString(sign.sign());
        } catch (Exception e) {
            log.error("微信支付签名异常", e);
            throw new RuntimeException("签名失败", e);
        }
    }

    /**
     * 加载商户私钥（PEM 格式）
     * 支持两种方式：
     * 1. 从 privateKeyPath 指定的 PEM 文件加载
     * 2. 从 mchKey 字段直接读取 Base64 编码的 PKCS8 私钥（兜底）
     */
    private PrivateKey loadPrivateKey() throws Exception {
        String privateKeyPath = props.getPrivateKeyPath();

        if (privateKeyPath != null && !privateKeyPath.isEmpty()) {
            // 方式1：从 PEM 文件加载
            String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(privateKeyPath)));
            // 去掉 PEM 头尾和换行
            String privateKeyPEM = content
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] keyBytes = Base64.getDecoder().decode(privateKeyPEM);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePrivate(spec);
        } else {
            // 方式2：兜底，从 mchKey 字段直接解码（需配置为 Base64 编码的 PKCS8 格式）
            byte[] keyBytes = Base64.getDecoder().decode(props.getMchKey());
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePrivate(spec);
        }
    }

    /**
     * JSAPI 支付参数
     */
    public record WxPayParams(
            String appId,
            String timeStamp,
            String nonceStr,
            String packageValue,
            String paySign
    ) {}
}
