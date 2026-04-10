package com.yejian.domain.identity.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 社区/小区实体
 */
@Data
@TableName("sys_community")
public class Community {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 小区名称 */
    private String name;

    /** 小区地址 */
    private String address;

    /** 总建筑面积（㎡） */
    private BigDecimal totalArea;

    /** 总户数 */
    private Integer totalCount;

    /** 楼栋数 */
    private Integer buildingCount;

    /** 物业公司名称 */
    private String propertyCompany;

    /** 业委会主任 */
    private String committeeHead;

    /** 物业费单价（元/㎡/月） */
    private BigDecimal propertyFeeUnitPrice;

    /** 状态: active / inactive */
    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
