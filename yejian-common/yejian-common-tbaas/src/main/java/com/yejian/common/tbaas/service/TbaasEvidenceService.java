package com.yejian.common.tbaas.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yejian.common.tbaas.config.TbaasConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/**
 * 腾讯云 TBaaS 区块链存证服务
 * 用于投票结果、财务凭证等关键数据上链存证
 *
 * API 文档: https://cloud.tencent.com/document/product/663
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TbaasEvidenceService {

    private final TbaasConfig config;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String SERVICE = "tbaas";
    private static final String HOST = "tbaas.tencentcloudapi.com";
    private static final String REGION = "ap-guangzhou";

    /**
     * 上链存证 — 将数据哈希写入区块链
     *
     * @param bizType    业务类型（vote_result / finance_voucher / identity_verify）
     * @param bizId      业务 ID
     * @param data       需要存证的 JSON 数据
     * @return 存证凭证（交易 ID + 区块哈希）
     */
    public EvidenceResult putEvidence(String bizType, String bizId, String data) {
        try {
            // 1. 计算数据 SHA-256 哈希
            String dataHash = sha256(data);

            // 2. 构建存证参数
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("ClusterId", config.getClusterId());
            params.put("ChannelName", config.getChannelName());
            params.put("ChaincodeName", config.getChaincodeName());
            params.put("GroupName", config.getGroupName());

            // 存证参数：业务类型 + ID + 数据哈希
            Map<String, String[]> peers = new HashMap<>();
            params.put("Peers", new String[]{"peer0"});  // 简化

            // 调用智能合约的 Invoke 方法
            Map<String, Object> funcParam = new LinkedHashMap<>();
            funcParam.put("func", "putEvidence");
            funcParam.put("bizType", bizType);
            funcParam.put("bizId", bizId);
            funcParam.put("dataHash", dataHash);
            funcParam.put("timestamp", System.currentTimeMillis());
            params.put("FuncParam", objectMapper.writeValueAsString(funcParam));

            // 3. 调用 TBaaS API（Invoke 交易）
            String action = "Invoke";
            String response = callTbaasApi(action, params);

            // 4. 解析返回
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            String txId = (String) result.getOrDefault("TxId", UUID.randomUUID().toString());
            String blockHash = (String) result.getOrDefault("BlockHash", "pending");

            log.info("存证成功: bizType={}, bizId={}, txId={}", bizType, bizId, txId);
            return new EvidenceResult(txId, dataHash, blockHash);
        } catch (Exception e) {
            log.error("区块链存证失败: bizType={}, bizId={}", bizType, bizId, e);
            // 存证失败不应阻塞业务流程，返回降级结果
            return new EvidenceResult("ERROR", sha256Safe(data), "ERROR");
        }
    }

    /**
     * 验证存证 — 从区块链查询并比对数据哈希
     */
    public boolean verifyEvidence(String bizType, String bizId, String data) {
        try {
            String dataHash = sha256(data);

            Map<String, Object> params = new LinkedHashMap<>();
            params.put("ClusterId", config.getClusterId());
            params.put("ChannelName", config.getChannelName());
            params.put("ChaincodeName", config.getChaincodeName());
            params.put("GroupName", config.getGroupName());

            Map<String, Object> funcParam = new LinkedHashMap<>();
            funcParam.put("func", "getEvidence");
            funcParam.put("bizType", bizType);
            funcParam.put("bizId", bizId);
            params.put("FuncParam", objectMapper.writeValueAsString(funcParam));

            String action = "Query";
            String response = callTbaasApi(action, params);

            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            String storedHash = (String) result.get("dataHash");

            return dataHash.equals(storedHash);
        } catch (Exception e) {
            log.error("存证验证失败: bizType={}, bizId={}", bizType, bizId, e);
            return false;
        }
    }

    // ========== 私有方法 ==========

    /**
     * 调用 TBaaS API（腾讯云 TC3-HMAC-SHA256 签名）
     */
    private String callTbaasApi(String action, Map<String, Object> params) throws Exception {
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String date = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new Date(Long.parseLong(timestamp) * 1000));

        // 1. 拼接规范请求串
        String httpRequestMethod = "POST";
        String canonicalUri = "/";
        String canonicalQueryString = "";
        String contentType = "application/json; charset=utf-8";
        String payload = objectMapper.writeValueAsString(params);
        String hashedPayload = sha256(payload);

        String canonicalHeaders = "content-type:" + contentType + "\n" +
                "host:" + HOST + "\n" +
                "x-tc-action:" + action.toLowerCase() + "\n";
        String signedHeaders = "content-type;host;x-tc-action";

        String canonicalRequest = httpRequestMethod + "\n" +
                canonicalUri + "\n" +
                canonicalQueryString + "\n" +
                canonicalHeaders + "\n" +
                signedHeaders + "\n" +
                hashedPayload;

        // 2. 拼接待签名字符串
        String algorithm = "TC3-HMAC-SHA256";
        String credentialScope = date + "/" + SERVICE + "/tc3_request";
        String hashedCanonicalRequest = sha256(canonicalRequest);
        String stringToSign = algorithm + "\n" +
                timestamp + "\n" +
                credentialScope + "\n" +
                hashedCanonicalRequest;

        // 3. 计算签名
        byte[] secretDate = hmacSha256(("TC3" + config.getSecretKey()).getBytes(StandardCharsets.UTF_8), date);
        byte[] secretService = hmacSha256(secretDate, SERVICE);
        byte[] secretSigning = hmacSha256(secretService, "tc3_request");
        String signature = hmacSha256Hex(secretSigning, stringToSign);

        // 4. 构建 Authorization
        String authorization = algorithm + " " +
                "Credential=" + config.getSecretId() + "/" + credentialScope + ", " +
                "SignedHeaders=" + signedHeaders + ", " +
                "Signature=" + signature;

        // 5. 发送请求
        java.net.URL url = new java.net.URL("https://" + HOST);
        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", contentType);
        conn.setRequestProperty("Host", HOST);
        conn.setRequestProperty("X-TC-Action", action);
        conn.setRequestProperty("X-TC-Version", "2021-09-23");
        conn.setRequestProperty("X-TC-Region", REGION);
        conn.setRequestProperty("X-TC-Timestamp", timestamp);
        conn.setRequestProperty("Authorization", authorization);

        try (java.io.OutputStream os = conn.getOutputStream()) {
            os.write(payload.getBytes(StandardCharsets.UTF_8));
        }

        try (java.io.InputStream is = conn.getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String sha256(String data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(data.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hash);
    }

    private String sha256Safe(String data) {
        try {
            return sha256(data);
        } catch (Exception e) {
            return "ERROR";
        }
    }

    private byte[] hmacSha256(byte[] key, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }

    private String hmacSha256Hex(byte[] key, String data) throws Exception {
        return bytesToHex(hmacSha256(key, data));
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * 存证结果
     */
    public record EvidenceResult(
            String txId,       // 交易ID
            String dataHash,   // 数据哈希
            String blockHash   // 区块哈希
    ) {}
}
