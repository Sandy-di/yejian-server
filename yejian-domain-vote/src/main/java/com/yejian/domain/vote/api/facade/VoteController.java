package com.yejian.domain.vote.api.facade;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yejian.common.core.result.R;
import com.yejian.domain.vote.api.dto.CastVoteRequest;
import com.yejian.domain.vote.api.dto.VoteRequest;
import com.yejian.domain.vote.application.VoteApplicationService;
import com.yejian.domain.vote.domain.entity.Vote;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 投票接口
 */
@Tag(name = "投票接口")
@RestController
@RequestMapping("/api/vote")
@RequiredArgsConstructor
public class VoteController {

    private final VoteApplicationService voteService;

    @Operation(summary = "投票列表")
    @SaCheckLogin
    @GetMapping("/list")
    public R<Page<Vote>> list(
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(voteService.listVotes(communityId, status, page, size));
    }

    @Operation(summary = "投票详情")
    @SaCheckLogin
    @GetMapping("/{voteId}")
    public R<Vote> detail(@PathVariable Long voteId) {
        return R.ok(voteService.getVoteDetail(voteId));
    }

    @Operation(summary = "发起投票")
    @SaCheckLogin
    @PostMapping("/create")
    public R<Vote> create(@Valid @RequestBody VoteRequest request) {
        return R.ok(voteService.createVote(request));
    }

    @Operation(summary = "投票表决")
    @SaCheckLogin
    @PostMapping("/cast")
    public R<Void> cast(@Valid @RequestBody CastVoteRequest request) {
        voteService.castVote(request);
        return R.ok();
    }

    @Operation(summary = "关闭投票（业委会操作）")
    @SaCheckLogin
    @PostMapping("/close/{voteId}")
    public R<Void> close(@PathVariable Long voteId) {
        voteService.closeVote(voteId);
        return R.ok();
    }
}
