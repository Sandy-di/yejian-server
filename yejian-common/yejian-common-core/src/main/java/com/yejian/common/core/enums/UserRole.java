package com.yejian.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户角色
 */
@Getter
@AllArgsConstructor
public enum UserRole {

    OWNER("owner", "业主"),
    PROPERTY("property", "物业"),
    COMMITTEE("committee", "业委会"),
    SUPER_ADMIN("super_admin", "超级管理员");

    private final String code;
    private final String description;

    public static UserRole of(String code) {
        for (UserRole r : values()) {
            if (r.code.equals(code)) return r;
        }
        throw new IllegalArgumentException("无效的角色: " + code);
    }
}
