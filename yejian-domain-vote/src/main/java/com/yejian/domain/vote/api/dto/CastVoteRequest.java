package com.yejian.domain.vote.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 投票表决请求
 */
@Data
public class CastVoteRequest {

    @NotNull(message = "投票ID不能为空")
    private Long voteId;

    @NotBlank(message = "选择的选项不能为空")
    private String option;
}
