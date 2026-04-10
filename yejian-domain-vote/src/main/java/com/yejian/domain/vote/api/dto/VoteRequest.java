package com.yejian.domain.vote.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 发起投票请求
 */
@Data
public class VoteRequest {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "投票类型不能为空")
    private String type;

    @NotBlank(message = "描述不能为空")
    private String description;

    @NotNull(message = "选项不能为空")
    private List<String> options;

    @NotNull(message = "最低核验等级不能为空")
    private Integer requireLevel;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
}
