package com.yejian.domain.finance.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 财务记录实体
 */
@Data
@TableName(value = "biz_finance_record", autoResultMap = true)
public class FinanceRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 编号 */
    private String financeNo;

    /** 标题 */
    private String title;

    /** 分类: 公共收益/维修支出/绿化支出/其他 */
    private String category;

    /** 金额 */
    private BigDecimal amount;

    /** 类型: income / expense */
    private String type;

    /** 日期 */
    private LocalDateTime date;

    /** 描述 */
    private String description;

    /** 凭证文件URL列表 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> vouchers;

    /** 审批人列表 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> approvedBy;

    /** 状态: published / pending_approval */
    private String status;

    /** 社区ID */
    private Long communityId;

    /** 区块链存证哈希 */
    private String chainHash;

    private LocalDateTime chainTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
