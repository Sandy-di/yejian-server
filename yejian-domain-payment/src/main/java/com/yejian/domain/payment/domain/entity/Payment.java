package com.yejian.domain.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 缴费记录实体
 */
@Data
@TableName("biz_payment")
public class Payment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 编号 */
    private String paymentNo;

    /** 类型: property_fee / parking_fee / water_fee / electricity_fee */
    private String type;

    /** 标题 */
    private String title;

    /** 金额 */
    private BigDecimal amount;

    /** 面积（物业费时使用） */
    private BigDecimal area;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 周期 */
    private String period;

    /** 状态: unpaid / paid / overdue */
    private String status;

    /** 到期日 */
    private LocalDate dueDate;

    /** 支付日期 */
    private LocalDateTime paidDate;

    /** 微信支付交易号 */
    private String transactionId;

    /** 社区ID */
    private Long communityId;

    /** 业主用户ID */
    private Long ownerId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
