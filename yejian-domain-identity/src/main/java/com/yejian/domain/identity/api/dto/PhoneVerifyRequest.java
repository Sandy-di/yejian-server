package com.yejian.domain.identity.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 手机号验证请求（L1核验）
 * 微信获取手机号后传 encryptedData + iv
 */
@Data
public class PhoneVerifyRequest {

    @NotBlank(message = "加密数据不能为空")
    private String encryptedData;

    @NotBlank(message = "iv不能为空")
    private String iv;
}
