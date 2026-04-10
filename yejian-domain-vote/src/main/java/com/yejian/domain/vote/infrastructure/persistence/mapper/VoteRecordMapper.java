package com.yejian.domain.vote.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yejian.domain.vote.domain.entity.VoteRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VoteRecordMapper extends BaseMapper<VoteRecord> {
}
