package com.yejian.domain.vote.domain.service;

import com.yejian.domain.vote.domain.entity.Vote;
import com.yejian.domain.vote.domain.entity.VoteRecord;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 投票领域服务：核心表决算法
 */
public class VoteDomainService {

    /**
     * 判定投票是否通过
     *
     * 双过半: 参与率 > 50% AND 同意率 > 50%（人数+面积双重）
     * 双3/4: 参与率 > 75% AND 同意率 > 75%（人数+面积双重）
     *
     * @param vote 投票实体
     * @param agreeOption 同意选项的文本
     * @return 是否通过
     */
    public static boolean isPassed(Vote vote, String agreeOption) {
        BigDecimal threshold = vote.getThreshold();

        // 1. 参与率检查
        boolean participationCountPassed = ratio(vote.getParticipatedCount(), vote.getTotalCount())
                .compareTo(threshold) >= 0;
        boolean participationAreaPassed = ratio(vote.getParticipatedArea(), vote.getTotalArea())
                .compareTo(threshold) >= 0;

        if (!participationCountPassed || !participationAreaPassed) {
            return false;
        }

        // 2. 同意率检查
        Vote.VoteResultItem agreeResult = vote.getResults().get(agreeOption);
        if (agreeResult == null) {
            return false;
        }

        boolean agreeCountPassed = ratio(agreeResult.getCount(), vote.getParticipatedCount())
                .compareTo(threshold) >= 0;
        boolean agreeAreaPassed = ratio(agreeResult.getArea(), vote.getParticipatedArea())
                .compareTo(threshold) >= 0;

        return agreeCountPassed && agreeAreaPassed;
    }

    /**
     * 检查用户是否有权投票
     */
    public static boolean canVote(Integer userVerifyLevel, Integer requireLevel) {
        return userVerifyLevel >= requireLevel;
    }

    /**
     * 计算比率
     */
    private static BigDecimal ratio(Integer part, Integer total) {
        if (total == null || total == 0) return BigDecimal.ZERO;
        return new BigDecimal(part).divide(new BigDecimal(total), 4, RoundingMode.HALF_UP);
    }

    private static BigDecimal ratio(BigDecimal part, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return part.divide(total, 4, RoundingMode.HALF_UP);
    }
}
