package com.yejian.domain.identity.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yejian.domain.identity.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT COALESCE(SUM(area), 0) FROM sys_user WHERE community_id = #{communityId} AND deleted = 0 AND verify_level > 0")
    BigDecimal sumAreaByCommunityId(@Param("communityId") Long communityId);
}
