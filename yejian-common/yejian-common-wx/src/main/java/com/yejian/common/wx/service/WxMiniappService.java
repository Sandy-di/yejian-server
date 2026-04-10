package com.yejian.common.wx.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yejian.common.wx.config.WxMiniappProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 微信小程序服务 — code2session + 手机号解密 + 订阅消息
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxMiniappService {

    private final WxMiniappProperties props;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String CODE2SESSION_URL =
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    /**
     * 微信登录 code2session，返回 openid 和 session_key
     */
    public WxSession code2Session(String code) {
        String url = String.format(CODE2SESSION_URL, props.getAppId(), props.getAppSecret(), code);
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode json = objectMapper.readTree(response.getBody());

            if (json.has("errcode") && json.get("errcode").asInt() != 0) {
                log.error("微信 code2session 失败: {}", json);
                throw new RuntimeException("微信登录失败: " + json.get("errmsg").asText());
            }

            String openid = json.get("openid").asText();
            String sessionKey = json.get("session_key").asText();
            String unionid = json.has("unionid") ? json.get("unionid").asText() : null;

            return new WxSession(openid, sessionKey, unionid);
        } catch (Exception e) {
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            log.error("微信 code2session 异常", e);
            throw new RuntimeException("微信登录异常", e);
        }
    }

    /**
     * 获取小程序全局唯一后台接口调用凭据（access_token）
     */
    public String getAccessToken() {
        String url = String.format(
                "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
                props.getAppId(), props.getAppSecret());
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode json = objectMapper.readTree(response.getBody());
            return json.get("access_token").asText();
        } catch (Exception e) {
            log.error("获取 access_token 异常", e);
            throw new RuntimeException("获取微信 access_token 失败", e);
        }
    }

    /**
     * 发送订阅消息
     *
     * @param openid      接收者 openid
     * @param templateId  模板 ID
     * @param page        跳转页面
     * @param data        模板数据 (key -> value)
     */
    public boolean sendSubscribeMessage(String openid, String templateId, String page,
                                         java.util.Map<String, String> data) {
        try {
            String accessToken = getAccessToken();
            String url = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=" + accessToken;

            java.util.Map<String, Object> body = new java.util.HashMap<>();
            body.put("touser", openid);
            body.put("template_id", templateId);
            body.put("page", page);

            // 构建 data 字段
            java.util.Map<String, Object> templateData = new java.util.HashMap<>();
            data.forEach((key, value) -> {
                java.util.Map<String, String> valMap = new java.util.HashMap<>();
                valMap.put("value", value);
                templateData.put(key, valMap);
            });
            body.put("data", templateData);

            String jsonBody = objectMapper.writeValueAsString(body);
            ResponseEntity<String> response = restTemplate.postForEntity(url, jsonBody, String.class);
            JsonNode json = objectMapper.readTree(response.getBody());

            int errcode = json.get("errcode").asInt();
            if (errcode != 0) {
                log.warn("订阅消息发送失败: openid={}, errcode={}, errmsg={}", openid, errcode, json.get("errmsg"));
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("发送订阅消息异常: openid={}", openid, e);
            return false;
        }
    }

    /**
     * 微信会话信息
     */
    public record WxSession(String openid, String sessionKey, String unionid) {
    }
}
