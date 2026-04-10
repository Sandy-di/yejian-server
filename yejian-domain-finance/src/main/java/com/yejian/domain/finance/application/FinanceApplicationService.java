package com.yejian.domain.finance.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yejian.common.core.exception.BusinessException;
import com.yejian.domain.finance.domain.entity.FinanceRecord;
import com.yejian.domain.finance.infrastructure.persistence.mapper.FinanceRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 财务应用服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceApplicationService {

    private final FinanceRecordMapper financeRecordMapper;

    /**
     * 财务列表
     */
    public Page<FinanceRecord> listFinance(Long communityId, String type, String category,
                                            int page, int size) {
        LambdaQueryWrapper<FinanceRecord> wrapper = new LambdaQueryWrapper<FinanceRecord>()
                .eq(communityId != null, FinanceRecord::getCommunityId, communityId)
                .eq(type != null, FinanceRecord::getType, type)
                .eq(category != null, FinanceRecord::getCategory, category)
                .orderByDesc(FinanceRecord::getDate);
        return financeRecordMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 财务详情
     */
    public FinanceRecord getFinanceDetail(Long financeId) {
        FinanceRecord record = financeRecordMapper.selectById(financeId);
        if (record == null) {
            throw BusinessException.notFound("财务记录不存在");
        }
        return record;
    }

    /**
     * 财务汇总统计
     */
    public Map<String, BigDecimal> getFinanceSummary(Long communityId) {
        // TODO: 优化为一条 SQL 聚合查询
        LambdaQueryWrapper<FinanceRecord> baseWrapper = new LambdaQueryWrapper<FinanceRecord>()
                .eq(FinanceRecord::getCommunityId, communityId)
                .eq(FinanceRecord::getStatus, "published");

        Long incomeCount = financeRecordMapper.selectCount(
                baseWrapper.eq(FinanceRecord::getType, "income"));
        Long expenseCount = financeRecordMapper.selectCount(
                baseWrapper.eq(FinanceRecord::getType, "expense"));

        Map<String, BigDecimal> summary = new HashMap<>();
        summary.put("totalIncome", BigDecimal.ZERO); // TODO: SUM查询
        summary.put("totalExpense", BigDecimal.ZERO);
        summary.put("balance", BigDecimal.ZERO);
        return summary;
    }

    /**
     * 发布财务记录（业委会操作）
     */
    @Transactional
    public FinanceRecord publishFinance(FinanceRecord record) {
        record.setFinanceNo("F" + System.currentTimeMillis());
        record.setStatus("published");
        // TODO: TBaaS 上链存证
        financeRecordMapper.insert(record);
        log.info("财务记录已发布: financeId={}", record.getId());
        return record;
    }

    /**
     * 审批联署
     */
    @Transactional
    public void approveFinance(Long financeId, String approver) {
        FinanceRecord record = financeRecordMapper.selectById(financeId);
        if (record == null) throw BusinessException.notFound("财务记录不存在");
        if (record.getApprovedBy() != null) {
            record.getApprovedBy().add(approver);
        }
        financeRecordMapper.updateById(record);
        log.info("财务审批联署: financeId={}, approver={}", financeId, approver);
    }
}
