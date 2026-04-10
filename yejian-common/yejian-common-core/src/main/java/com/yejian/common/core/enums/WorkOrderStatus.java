package com.yejian.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工单状态
 */
@Getter
@AllArgsConstructor
public enum WorkOrderStatus {

    SUBMITTED("submitted", "已提交"),
    ACCEPTED("accepted", "已接单"),
    PROCESSING("processing", "处理中"),
    PENDING_CHECK("pending_check", "待验收"),
    COMPLETED("completed", "已完结"),
    REWORK("rework", "待复修"),
    CANCELLED("cancelled", "已取消");

    private final String code;
    private final String description;

    public static WorkOrderStatus of(String code) {
        for (WorkOrderStatus s : values()) {
            if (s.code.equals(code)) return s;
        }
        throw new IllegalArgumentException("无效的工单状态: " + code);
    }
}
