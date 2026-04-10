package com.yejian.domain.vote.application;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yejian.common.core.exception.BusinessException;
import com.yejian.domain.identity.domain.entity.Community;
import com.yejian.domain.identity.domain.entity.User;
import com.yejian.domain.identity.domain.repository.UserRepository;
import com.yejian.domain.identity.infrastructure.persistence.mapper.CommunityMapper;
import com.yejian.domain.vote.api.dto.CastVoteRequest;
import com.yejian.domain.vote.api.dto.VoteRequest;
import com.yejian.domain.vote.domain.entity.Vote;
import com.yejian.domain.vote.domain.entity.VoteRecord;
import com.yejian.domain.vote.domain.service.VoteDomainService;
import com.yejian.domain.vote.infrastructure.persistence.mapper.VoteMapper;
import com.yejian.domain.vote.infrastructure.persistence.mapper.VoteRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;

/**
 * 投票应用服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VoteApplicationService {

    private final VoteMapper voteMapper;
    private final VoteRecordMapper voteRecordMapper;
    private final UserRepository userRepository;
    private final CommunityMapper communityMapper;

    /**
     * 查询投票列表
     */
    public Page<Vote> listVotes(Long communityId, String status, int page, int size) {
        LambdaQueryWrapper<Vote> wrapper = new LambdaQueryWrapper<Vote>()
                .eq(communityId != null, Vote::getCommunityId, communityId)
                .eq(status != null, Vote::getStatus, status)
                .orderByDesc(Vote::getCreateTime);
        return voteMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 查询投票详情
     */
    public Vote getVoteDetail(Long voteId) {
        Vote vote = voteMapper.selectById(voteId);
        if (vote == null) {
            throw BusinessException.notFound("投票不存在");
        }
        return vote;
    }

    /**
     * 发起投票
     */
    @Transactional
    public Vote createVote(VoteRequest request) {
        long userId = StpUtil.getLoginIdAsLong();
        User user = userRepository.findById(userId);
        if (user == null || user.getVerifyLevel() < 3) {
            throw BusinessException.forbidden("需L3及以上核验等级才能发起投票");
        }
        if (user.getCommunityId() == null) {
            throw BusinessException.badRequest("请先完成房产信息核验");
        }

        Community community = communityMapper.selectById(user.getCommunityId());

        Vote vote = new Vote();
        vote.setVoteNo("V" + System.currentTimeMillis());
        vote.setTitle(request.getTitle());
        vote.setType(request.getType());
        vote.setThreshold("double_half".equals(request.getType()) ?
                new BigDecimal("0.5") : new BigDecimal("0.75"));
        vote.setStatus("active");
        vote.setRequireLevel(request.getRequireLevel());
        vote.setDescription(request.getDescription());
        vote.setOptions(request.getOptions());
        vote.setTotalArea(community != null ? community.getTotalArea() : BigDecimal.ZERO);
        vote.setTotalCount(community != null ? community.getTotalCount() : 0);
        vote.setParticipatedArea(BigDecimal.ZERO);
        vote.setParticipatedCount(0);
        vote.setCommunityId(user.getCommunityId());
        vote.setCreator(user.getName());
        vote.setStartTime(request.getStartTime());
        vote.setEndTime(request.getEndTime());

        // 初始化结果
        LinkedHashMap<String, Vote.VoteResultItem> results = new LinkedHashMap<>();
        for (String option : request.getOptions()) {
            Vote.VoteResultItem item = new Vote.VoteResultItem();
            item.setCount(0);
            item.setArea(BigDecimal.ZERO);
            results.put(option, item);
        }
        vote.setResults(results);

        voteMapper.insert(vote);
        log.info("投票已创建: voteId={}, title={}", vote.getId(), vote.getTitle());
        return vote;
    }

    /**
     * 投票表决
     */
    @Transactional
    public void castVote(CastVoteRequest request) {
        long userId = StpUtil.getLoginIdAsLong();
        User user = userRepository.findById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        Vote vote = voteMapper.selectById(request.getVoteId());
        if (vote == null) {
            throw BusinessException.notFound("投票不存在");
        }
        if (!"active".equals(vote.getStatus())) {
            throw BusinessException.badRequest("投票不在进行中");
        }
        if (!VoteDomainService.canVote(user.getVerifyLevel(), vote.getRequireLevel())) {
            throw BusinessException.forbidden("核验等级不足，需要L" + vote.getRequireLevel());
        }

        // 检查是否已投过
        Long existCount = voteRecordMapper.selectCount(
                new LambdaQueryWrapper<VoteRecord>()
                        .eq(VoteRecord::getVoteId, vote.getId())
                        .eq(VoteRecord::getUserId, userId)
        );
        if (existCount > 0) {
            throw BusinessException.badRequest("您已投过票");
        }

        // 记录投票
        VoteRecord record = new VoteRecord();
        record.setVoteId(vote.getId());
        record.setUserId(userId);
        record.setOption(request.getOption());
        record.setUserArea(user.getArea() != null ? user.getArea() : BigDecimal.ZERO);
        record.setCommunityId(vote.getCommunityId());
        voteRecordMapper.insert(record);

        // 更新投票统计
        vote.setParticipatedCount(vote.getParticipatedCount() + 1);
        vote.setParticipatedArea(vote.getParticipatedArea().add(record.getUserArea()));

        Vote.VoteResultItem resultItem = vote.getResults().get(request.getOption());
        if (resultItem != null) {
            resultItem.setCount(resultItem.getCount() + 1);
            resultItem.setArea(resultItem.getArea().add(record.getUserArea()));
        }

        voteMapper.updateById(vote);
        log.info("投票记录: userId={}, voteId={}, option={}", userId, vote.getId(), request.getOption());
    }

    /**
     * 关闭投票并上链存证
     */
    @Transactional
    public void closeVote(Long voteId) {
        Vote vote = voteMapper.selectById(voteId);
        if (vote == null) {
            throw BusinessException.notFound("投票不存在");
        }
        vote.setStatus("closed");
        // TODO: 调用 TBaaS 上链存证
        // String chainHash = tbaasService.certify(vote);
        // vote.setChainHash(chainHash);
        // vote.setChainTime(LocalDateTime.now());
        voteMapper.updateById(vote);
        log.info("投票已关闭: voteId={}", voteId);
    }
}
