package com.yejian.domain.identity.domain.repository;

import com.yejian.domain.identity.domain.entity.User;

/**
 * 用户仓库接口（领域层定义，基础设施层实现）
 */
public interface UserRepository {

    User findByOpenid(String openid);

    User findById(Long id);

    User save(User user);

    User update(User user);

    /**
     * 统计社区内总人数
     */
    int countByCommunityId(Long communityId);

    /**
     * 统计社区内总面积
     */
    java.math.BigDecimal sumAreaByCommunityId(Long communityId);
}
