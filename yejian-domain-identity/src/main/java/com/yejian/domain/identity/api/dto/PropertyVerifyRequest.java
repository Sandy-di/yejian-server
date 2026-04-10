package com.yejian.domain.identity.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 房产信息验证请求（L2核验）
 */
@Data
public class PropertyVerifyRequest {

    @NotNull(message = "社区ID不能为空")
    private Long communityId;

    @NotBlank(message = "楼栋房号不能为空")
    private String building;

    @NotNull(message = "面积不能为空")
    private BigDecimal area;

    /** 房产证号（可选，用于更严格核验） */
    private String propertyCertNo;
}
