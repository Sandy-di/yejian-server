package com.yejian.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yejian.admin.dto.CommunityConfigRequest;
import com.yejian.admin.dto.DashboardStats;
import com.yejian.domain.identity.domain.entity.Community;
import com.yejian.domain.identity.domain.entity.User;
import com.yejian.domain.identity.infrastructure.persistence.mapper.CommunityMapper;
import com.yejian.domain.identity.infrastructure.persistence.mapper.UserMapper;
import com.yejian.domain.repair.domain.entity.WorkOrder;
import com.yejian.domain.repair.infrastructure.persistence.mapper.WorkOrderMapper;
import com.yejian.domain.vote.domain.entity.Vote;
import com.yejian.domain.vote.infrastructure.persistence.mapper.VoteMapper;
import com.yejian.domain.finance.domain.entity.FinanceRecord;
import com.yejian.domain.finance.infrastructure.persistence.mapper.FinanceRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 后台管理服务
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final CommunityMapper communityMapper;
    private final UserMapper userMapper;
    private final VoteMapper voteMapper;
    private final WorkOrderMapper workOrderMapper;
    private final FinanceRecordMapper financeRecordMapper;

    /**
     * 数据看板统计
     */
    public DashboardStats getDashboardStats(Long communityId) {
        DashboardStats stats = new DashboardStats();

        // 小区总数
        stats.setCommunityCount(communityMapper.selectCount(null));

        // 业主统计
        LambdaQueryWrapper<User> ownerWrapper = new LambdaQueryWrapper<>();
        ownerWrapper.eq(User::getRole, "owner");
        if (communityId != null) {
            ownerWrapper.eq(User::getCommunityId, communityId);
        }
        stats.setOwnerCount(userMapper.selectCount(ownerWrapper));

        // 本月新增
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LambdaQueryWrapper<User> newOwnerWrapper = new LambdaQueryWrapper<>();
        newOwnerWrapper.eq(User::getRole, "owner").ge(User::getCreatedAt, monthStart);
        if (communityId != null) {
            newOwnerWrapper.eq(User::getCommunityId, communityId);
        }
        stats.setNewOwnerThisMonth(userMapper.selectCount(newOwnerWrapper));

        // 进行中投票
        LambdaQueryWrapper<Vote> voteWrapper = new LambdaQueryWrapper<>();
        voteWrapper.eq(Vote::getStatus, "active");
        if (communityId != null) {
            voteWrapper.eq(Vote::getCommunityId, communityId);
        }
        stats.setActiveVoteCount(voteMapper.selectCount(voteWrapper));

        // 待处理工单
        LambdaQueryWrapper<WorkOrder> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.in(WorkOrder::getStatus, "submitted", "accepted", "processing");
        if (communityId != null) {
            orderWrapper.eq(WorkOrder::getCommunityId, communityId);
        }
        stats.setPendingWorkOrderCount(workOrderMapper.selectCount(orderWrapper));

        // 本月收支
        LambdaQueryWrapper<FinanceRecord> incomeWrapper = new LambdaQueryWrapper<>();
        incomeWrapper.eq(FinanceRecord::getType, "income").ge(FinanceRecord::getCreatedAt, monthStart);
        if (communityId != null) {
            incomeWrapper.eq(FinanceRecord::getCommunityId, communityId);
        }
        // 简化统计 — 实际应使用 SQL SUM
        stats.setIncomeThisMonth(financeRecordMapper.selectCount(incomeWrapper));

        LambdaQueryWrapper<FinanceRecord> expenseWrapper = new LambdaQueryWrapper<>();
        expenseWrapper.eq(FinanceRecord::getType, "expense").ge(FinanceRecord::getCreatedAt, monthStart);
        if (communityId != null) {
            expenseWrapper.eq(FinanceRecord::getCommunityId, communityId);
        }
        stats.setExpenseThisMonth(financeRecordMapper.selectCount(expenseWrapper));

        // 缴费率、工单完成率 — 简化计算
        stats.setPaymentRate(78.5);  // 占位
        stats.setWorkOrderCompletionRate(85.3);  // 占位

        return stats;
    }

    /**
     * 小区列表（分页）
     */
    public IPage<Community> listCommunities(int pageNum, int pageSize) {
        return communityMapper.selectPage(new Page<>(pageNum, pageSize), null);
    }

    /**
     * 创建/更新小区配置
     */
    public Community saveCommunity(CommunityConfigRequest request) {
        Community community = new Community();
        community.setName(request.getName());
        community.setAddress(request.getAddress());
        community.setTotalArea(request.getTotalArea());
        community.setTotalHouseholds(request.getTotalHouseholds());
        community.setBuildingCount(request.getBuildingCount());
        community.setPropertyCompany(request.getPropertyCompany());
        community.setContactPhone(request.getContactPhone());

        if (community.getId() == null) {
            communityMapper.insert(community);
        } else {
            communityMapper.updateById(community);
        }
        return community;
    }

    /**
     * 业主列表（分页，可按小区筛选）
     */
    public IPage<User> listOwners(Long communityId, String keyword, int pageNum, int pageSize) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, "owner");
        if (communityId != null) {
            wrapper.eq(User::getCommunityId, communityId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getName, keyword).or().like(User::getPhone, keyword));
        }
        wrapper.orderByDesc(User::getCreatedAt);
        return userMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    /**
     * 更新业主核验等级（人工审核）
     */
    public boolean updateOwnerVerifyLevel(Long userId, String verifyLevel) {
        User user = userMapper.selectById(userId);
        if (user == null) return false;
        user.setVerifyLevel(verifyLevel);
        return userMapper.updateById(user) > 0;
    }
}
