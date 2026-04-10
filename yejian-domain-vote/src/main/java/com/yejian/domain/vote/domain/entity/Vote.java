package com.yejian.domain.vote.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 投票实体
 */
@Data
@TableName(value = "biz_vote", autoResultMap = true)
public class Vote {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 投票编号（业务ID，如 V001） */
    private String voteNo;

    /** 标题 */
    private String title;

    /** 投票类型: double_half / double_three_quarter */
    private String type;

    /** 通过阈值（0.5 或 0.75） */
    private BigDecimal threshold;

    /** 状态: draft / active / closed / published */
    private String status;

    /** 最低核验等级要求 */
    private Integer requireLevel;

    /** 描述 */
    private String description;

    /** 投票选项（JSON数组） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private java.util.List<String> options;

    /** 总建筑面积 */
    private BigDecimal totalArea;

    /** 总户数 */
    private Integer totalCount;

    /** 已参与面积 */
    private BigDecimal participatedArea;

    /** 已参与人数 */
    private Integer participatedCount;

    /** 投票结果（JSON: option -> {count, area}） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, VoteResultItem> results;

    /** 发起人 */
    private String creator;

    /** 社区ID */
    private Long communityId;

    /** 区块链存证哈希 */
    private String chainHash;

    /** 区块链存证时间 */
    private LocalDateTime chainTime;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    /**
     * 投票结果项
     */
    @Data
    public static class VoteResultItem {
        private Integer count;
        private BigDecimal area;
    }
}
