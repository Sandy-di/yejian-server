package com.yejian.domain.identity.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应
 */
@Data
@Builder
public class LoginResponse {

    /** Sa-Token 令牌 */
    private String token;

    /** 用户 openid */
    private String openid;

    /** 用户姓名 */
    private String name;

    /** 角色 */
    private String role;

    /** 核验等级 */
    private Integer verifyLevel;

    /** 社区ID */
    private Long communityId;

    /** 社区名称 */
    private String communityName;

    /** 楼栋房号 */
    private String building;

    /** 面积 */
    private java.math.BigDecimal area;
}
