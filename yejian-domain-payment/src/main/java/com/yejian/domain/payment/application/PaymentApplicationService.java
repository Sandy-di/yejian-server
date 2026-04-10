package com.yejian.domain.payment.application;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yejian.common.core.exception.BusinessException;
import com.yejian.domain.payment.domain.entity.Payment;
import com.yejian.domain.payment.infrastructure.persistence.mapper.PaymentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 缴费支付应用服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentApplicationService {

    private final PaymentMapper paymentMapper;

    /**
     * 我的缴费列表
     */
    public Page<Payment> listMyPayments(String status, int page, int size) {
        long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<Payment>()
                .eq(Payment::getOwnerId, userId)
                .eq(status != null, Payment::getStatus, status)
                .orderByDesc(Payment::getCreateTime);
        return paymentMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 缴费详情
     */
    public Payment getPaymentDetail(Long paymentId) {
        Payment payment = paymentMapper.selectById(paymentId);
        if (payment == null) {
            throw BusinessException.notFound("缴费记录不存在");
        }
        return payment;
    }

    /**
     * 发起微信支付
     * 返回小程序支付所需的参数
     */
    @Transactional
    public Map<String, String> createPayment(Long paymentId) {
        Payment payment = paymentMapper.selectById(paymentId);
        if (payment == null) {
            throw BusinessException.notFound("缴费记录不存在");
        }
        if (!"unpaid".equals(payment.getStatus())) {
            throw BusinessException.badRequest("该账单已支付");
        }

        long userId = StpUtil.getLoginIdAsLong();
        if (!payment.getOwnerId().equals(userId)) {
            throw BusinessException.forbidden("无权支付此账单");
        }

        // TODO: 调用微信支付 JSAPI 统一下单
        // WxPayJsapiResult result = wxPayService.createOrder(
        //         payment.getPaymentNo(), payment.getAmount(), openid);
        // return result.getPaySignInfo();

        // 开发阶段：模拟返回
        payment.setStatus("paid");
        payment.setPaidDate(LocalDateTime.now());
        payment.setTransactionId("TX" + System.currentTimeMillis());
        paymentMapper.updateById(payment);

        log.info("缴费成功: paymentId={}, transactionId={}", paymentId, payment.getTransactionId());
        return Map.of("status", "paid", "transactionId", payment.getTransactionId());
    }

    /**
     * 微信支付回调处理
     */
    @Transactional
    public void handlePayCallback(String paymentNo, String transactionId) {
        Payment payment = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>().eq(Payment::getPaymentNo, paymentNo)
        );
        if (payment == null) {
            log.warn("支付回调：缴费记录不存在 paymentNo={}", paymentNo);
            return;
        }
        if ("paid".equals(payment.getStatus())) {
            log.info("支付回调：重复通知，忽略 paymentNo={}", paymentNo);
            return;
        }
        payment.setStatus("paid");
        payment.setPaidDate(LocalDateTime.now());
        payment.setTransactionId(transactionId);
        paymentMapper.updateById(payment);
        log.info("支付回调处理成功: paymentNo={}, transactionId={}", paymentNo, transactionId);
    }
}
