package com.yejian.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 投票类型与规则
 */
@Getter
@AllArgsConstructor
public enum VoteType {

    DOUBLE_HALF("double_half", "双过半", 0.5),
    DOUBLE_THREE_QUARTER("double_three_quarter", "双3/4", 0.75);

    private final String code;
    private final String description;
    private final double threshold;

    public static VoteType of(String code) {
        for (VoteType v : values()) {
            if (v.code.equals(code)) return v;
        }
        throw new IllegalArgumentException("无效的投票类型: " + code);
    }
}
