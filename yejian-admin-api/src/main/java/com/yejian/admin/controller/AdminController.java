package com.yejian.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yejian.admin.dto.CommunityConfigRequest;
import com.yejian.admin.dto.DashboardStats;
import com.yejian.admin.service.AdminService;
import com.yejian.common.core.result.R;
import com.yejian.domain.identity.domain.entity.Community;
import com.yejian.domain.identity.domain.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 后台管理 API
 */
@Tag(name = "后台管理", description = "数据看板、小区配置、用户管理")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ==================== 数据看板 ====================

    @Operation(summary = "数据看板统计")
    @GetMapping("/dashboard")
    public R<DashboardStats> dashboard(
            @RequestParam(required = false) Long communityId) {
        return R.ok(adminService.getDashboardStats(communityId));
    }

    // ==================== 小区管理 ====================

    @Operation(summary = "小区列表")
    @GetMapping("/communities")
    public R<IPage<Community>> listCommunities(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminService.listCommunities(pageNum, pageSize));
    }

    @Operation(summary = "创建/更新小区配置")
    @PostMapping("/communities")
    public R<Community> saveCommunity(@RequestBody @Valid CommunityConfigRequest request) {
        return R.ok(adminService.saveCommunity(request));
    }

    @Operation(summary = "小区详情")
    @GetMapping("/communities/{id}")
    public R<Community> getCommunity(@PathVariable Long id) {
        return R.ok(adminService.getCommunity(id));
    }

    // ==================== 业主管理 ====================

    @Operation(summary = "业主列表")
    @GetMapping("/owners")
    public R<IPage<User>> listOwners(
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminService.listOwners(communityId, keyword, pageNum, pageSize));
    }

    @Operation(summary = "审核业主核验等级")
    @PutMapping("/owners/{userId}/verify-level")
    public R<Boolean> updateVerifyLevel(
            @PathVariable Long userId,
            @RequestBody Map<String, String> body) {
        String verifyLevel = body.get("verifyLevel");
        return R.ok(adminService.updateOwnerVerifyLevel(userId, verifyLevel));
    }

    // ==================== 系统配置 ====================

    @Operation(summary = "获取系统配置")
    @GetMapping("/config")
    public R<Map<String, Object>> getSystemConfig() {
        // 返回系统级配置项
        return R.ok(Map.of(
                "version", "1.0.0",
                "voteTypes", new String[]{"double_half", "double_three_quarter"},
                "verifyLevels", new String[]{"L0", "L1", "L2", "L3", "L4"},
                "slaDefaults", Map.of(
                        "responseHours", 2,
                        "processHours", 48
                )
        ));
    }
}
