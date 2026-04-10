package com.yejian.domain.identity.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yejian.domain.identity.domain.entity.Community;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommunityMapper extends BaseMapper<Community> {
}
