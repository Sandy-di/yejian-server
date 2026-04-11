package com.yejian.admin.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 小区配置请求 DTO
 */
@Data
public class CommunityConfigRequest {

    /** 小区 ID（更新时必传，新增时为空） */
    private Long id;

    /** 小区名称 */
    @NotBlank(message = "小区名称不能为空")
    private String name;

    /** 小区地址 */
    @NotBlank(message = "小区地址不能为空")
    private String address;

    /** 总建筑面积（㎡） */
    @NotNull(message = "总建筑面积不能为空")
    private Double totalArea;

    /** 总户数 */
    @NotNull(message = "总户数不能为空")
    private Integer totalHouseholds;

    /** 楼栋数 */
    private Integer buildingCount;

    /** 物业公司名称 */
    private String propertyCompany;

    /** 业委会负责人 */
    private String committeeHead;

    /** 联系电话 */
    private String contactPhone;

    /** 物业费标准（元/㎡/月） */
    private Double propertyFeeRate;

    /** 车位费标准（元/月） */
    private Double parkingFeeRate;

    /** 工单 SLA 响应时间（小时） */
    private Integer slaResponseHours;

    /** 工单 SLA 处理时间（小时） */
    private Integer slaProcessHours;

    /** 投票最低核验等级 (L1-L4) */
    private String voteMinVerifyLevel;
}
