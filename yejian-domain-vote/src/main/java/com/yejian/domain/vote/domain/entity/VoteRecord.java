package com.yejian.domain.vote.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 投票记录（单个用户的投票）
 */
@Data
@TableName("biz_vote_record")
public class VoteRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 投票ID */
    private Long voteId;

    /** 用户ID */
    private Long userId;

    /** 选择的选项 */
    private String option;

    /** 用户面积（投票时快照） */
    private BigDecimal userArea;

    /** 社区ID */
    private Long communityId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
