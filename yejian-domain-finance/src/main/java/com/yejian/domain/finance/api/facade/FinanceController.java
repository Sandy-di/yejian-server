package com.yejian.domain.finance.api.facade;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yejian.common.core.result.R;
import com.yejian.domain.finance.application.FinanceApplicationService;
import com.yejian.domain.finance.domain.entity.FinanceRecord;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 财务公开接口
 */
@Tag(name = "财务公开接口")
@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceApplicationService financeService;

    @Operation(summary = "财务列表")
    @SaCheckLogin
    @GetMapping("/list")
    public R<Page<FinanceRecord>> list(
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(financeService.listFinance(communityId, type, category, page, size));
    }

    @Operation(summary = "财务详情")
    @SaCheckLogin
    @GetMapping("/{financeId}")
    public R<FinanceRecord> detail(@PathVariable Long financeId) {
        return R.ok(financeService.getFinanceDetail(financeId));
    }

    @Operation(summary = "财务汇总")
    @SaCheckLogin
    @GetMapping("/summary")
    public R<Map<String, BigDecimal>> summary(@RequestParam Long communityId) {
        return R.ok(financeService.getFinanceSummary(communityId));
    }

    @Operation(summary = "审批联署")
    @SaCheckLogin
    @PostMapping("/approve/{financeId}")
    public R<Void> approve(@PathVariable Long financeId) {
        String approver = cn.dev33.satoken.stp.StpUtil.getLoginIdAsString();
        financeService.approveFinance(financeId, approver);
        return R.ok();
    }
}
