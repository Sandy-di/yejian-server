package com.yejian.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 身份核验等级
 */
@Getter
@AllArgsConstructor
public enum VerifyLevel {

    L0(0, "未核验"),
    L1(1, "手机号验证"),
    L2(2, "房产信息验证"),
    L3(3, "人脸识别"),
    L4(4, "线下核验");

    private final int level;
    private final String description;

    public static VerifyLevel of(int level) {
        for (VerifyLevel v : values()) {
            if (v.level == level) return v;
        }
        throw new IllegalArgumentException("无效的核验等级: " + level);
    }
}
