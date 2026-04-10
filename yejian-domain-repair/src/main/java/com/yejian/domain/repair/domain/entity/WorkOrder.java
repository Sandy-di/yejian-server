package com.yejian.domain.repair.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 报修工单实体
 */
@Data
@TableName(value = "biz_work_order", autoResultMap = true)
public class WorkOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 工单编号（如 W001） */
    private String orderNo;

    /** 标题 */
    private String title;

    /** 分类: 电梯故障/管道故障/安防设施/照明故障/其他 */
    private String category;

    /** 状态: submitted/accepted/processing/pending_check/completed/rework/cancelled */
    private String status;

    /** 描述 */
    private String description;

    /** 图片URL列表 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    /** 语音文件URL */
    private String voice;

    /** SLA起始时间 */
    private LocalDateTime slaStart;

    /** 接单时间 */
    private LocalDateTime acceptTime;

    /** 预约时间 */
    private String appointmentTime;

    /** 维修人员姓名 */
    private String staffName;

    /** 维修人员电话 */
    private String staffPhone;

    /** 业主姓名 */
    private String ownerName;

    /** 业主电话 */
    private String ownerPhone;

    /** 楼栋位置 */
    private String building;

    /** 评分 1-5 */
    private Integer rating;

    /** 评价内容 */
    private String comment;

    /** 完工照片 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> completePhotos;

    /** 社区ID */
    private Long communityId;

    /** 业主用户ID */
    private Long ownerId;

    /** 维修人员用户ID */
    private Long staffId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
