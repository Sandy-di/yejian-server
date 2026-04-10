package com.yejian.domain.payment.api.facade;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yejian.common.core.result.R;
import com.yejian.domain.payment.application.PaymentApplicationService;
import com.yejian.domain.payment.domain.entity.Payment;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 缴费支付接口
 */
@Tag(name = "缴费支付接口")
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentApplicationService paymentService;

    @Operation(summary = "我的缴费列表")
    @SaCheckLogin
    @GetMapping("/my")
    public R<Page<Payment>> myPayments(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(paymentService.listMyPayments(status, page, size));
    }

    @Operation(summary = "缴费详情")
    @SaCheckLogin
    @GetMapping("/{paymentId}")
    public R<Payment> detail(@PathVariable Long paymentId) {
        return R.ok(paymentService.getPaymentDetail(paymentId));
    }

    @Operation(summary = "发起支付")
    @SaCheckLogin
    @PostMapping("/pay/{paymentId}")
    public R<Map<String, String>> pay(@PathVariable Long paymentId) {
        return R.ok(paymentService.createPayment(paymentId));
    }
}
