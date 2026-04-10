package com.yejian.domain.repair.api.facade;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yejian.common.core.result.R;
import com.yejian.domain.repair.api.dto.CreateWorkOrderRequest;
import com.yejian.domain.repair.api.dto.RateWorkOrderRequest;
import com.yejian.domain.repair.application.RepairApplicationService;
import com.yejian.domain.repair.domain.entity.WorkOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 报修工单接口
 */
@Tag(name = "报修工单接口")
@RestController
@RequestMapping("/api/repair")
@RequiredArgsConstructor
public class RepairController {

    private final RepairApplicationService repairService;

    @Operation(summary = "工单列表（物业/业委会看全部，业主看自己）")
    @SaCheckLogin
    @GetMapping("/list")
    public R<Page<WorkOrder>> list(
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(repairService.listOrders(communityId, status, page, size));
    }

    @Operation(summary = "我的工单")
    @SaCheckLogin
    @GetMapping("/my")
    public R<Page<WorkOrder>> myOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(repairService.listMyOrders(page, size));
    }

    @Operation(summary = "工单详情")
    @SaCheckLogin
    @GetMapping("/{orderId}")
    public R<WorkOrder> detail(@PathVariable Long orderId) {
        return R.ok(repairService.getOrderDetail(orderId));
    }

    @Operation(summary = "提交报修")
    @SaCheckLogin
    @PostMapping("/create")
    public R<WorkOrder> create(@Valid @RequestBody CreateWorkOrderRequest request) {
        return R.ok(repairService.createOrder(request));
    }

    @Operation(summary = "接单（物业人员）")
    @SaCheckLogin
    @PostMapping("/accept/{orderId}")
    public R<Void> accept(@PathVariable Long orderId) {
        repairService.acceptOrder(orderId);
        return R.ok();
    }

    @Operation(summary = "开始处理")
    @SaCheckLogin
    @PostMapping("/process/{orderId}")
    public R<Void> startProcessing(@PathVariable Long orderId) {
        repairService.startProcessing(orderId);
        return R.ok();
    }

    @Operation(summary = "提交验收")
    @SaCheckLogin
    @PostMapping("/check/{orderId}")
    public R<Void> submitForCheck(@PathVariable Long orderId) {
        repairService.submitForCheck(orderId);
        return R.ok();
    }

    @Operation(summary = "评价验收")
    @SaCheckLogin
    @PostMapping("/rate/{orderId}")
    public R<Void> rate(@PathVariable Long orderId, @Valid @RequestBody RateWorkOrderRequest request) {
        repairService.rateOrder(orderId, request);
        return R.ok();
    }
}
