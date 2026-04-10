package com.yejian.admin.dto;

import lombok.Data;

/**
 * 数据看板统计 DTO
 */
@Data
public class DashboardStats {

    /** 小区总数 */
    private long communityCount;

    /** 业主总数 */
    private long ownerCount;

    /** 本月新增业主 */
    private long newOwnerThisMonth;

    /** 进行中投票 */
    private long activeVoteCount;

    /** 待处理工单 */
    private long pendingWorkOrderCount;

    /** 本月收入（分） */
    private long incomeThisMonth;

    /** 本月支出（分） */
    private long expenseThisMonth;

    /** 缴费率（百分比） */
    private double paymentRate;

    /** 工单完成率（百分比） */
    private double workOrderCompletionRate;
}
