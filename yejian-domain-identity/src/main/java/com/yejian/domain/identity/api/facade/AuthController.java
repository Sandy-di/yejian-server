package com.yejian.domain.identity.api.facade;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.yejian.common.core.result.R;
import com.yejian.domain.identity.api.dto.*;
import com.yejian.domain.identity.application.AuthApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证接口
 */
@Tag(name = "认证接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthApplicationService authService;

    @Operation(summary = "微信登录")
    @PostMapping("/wx-login")
    public R<LoginResponse> wxLogin(@Valid @RequestBody WxLoginRequest request) {
        return R.ok(authService.wxLogin(request.getCode()));
    }

    @Operation(summary = "获取当前用户信息")
    @SaCheckLogin
    @GetMapping("/me")
    public R<LoginResponse> me() {
        return R.ok(authService.getCurrentUser());
    }

    @Operation(summary = "L1核验 - 手机号验证")
    @SaCheckLogin
    @PostMapping("/verify/phone")
    public R<Void> verifyPhone(@Valid @RequestBody PhoneVerifyRequest request) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        authService.verifyPhone(userId, request.getEncryptedData(), request.getIv());
        return R.ok();
    }

    @Operation(summary = "L2核验 - 房产信息验证")
    @SaCheckLogin
    @PostMapping("/verify/property")
    public R<Void> verifyProperty(@Valid @RequestBody PropertyVerifyRequest request) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        authService.verifyProperty(userId, request.getCommunityId(),
                request.getBuilding(), request.getArea(), request.getPropertyCertNo());
        return R.ok();
    }

    @Operation(summary = "L3核验 - 人脸识别")
    @SaCheckLogin
    @PostMapping("/verify/face")
    public R<Void> verifyFace() {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        authService.verifyFace(userId);
        return R.ok();
    }

    @Operation(summary = "L4核验 - 线下核验（业委会/物业操作）")
    @SaCheckLogin
    @PostMapping("/verify/offline/{userId}")
    public R<Void> verifyOffline(@PathVariable Long userId) {
        long operatorId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        authService.verifyOffline(userId, operatorId);
        return R.ok();
    }

    @Operation(summary = "退出登录")
    @SaCheckLogin
    @PostMapping("/logout")
    public R<Void> logout() {
        cn.dev33.satoken.stp.StpUtil.logout();
        return R.ok();
    }
}
