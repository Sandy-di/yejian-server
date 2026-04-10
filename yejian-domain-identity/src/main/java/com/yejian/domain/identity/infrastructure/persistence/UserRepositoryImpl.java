package com.yejian.domain.identity.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yejian.domain.identity.domain.entity.User;
import com.yejian.domain.identity.domain.repository.UserRepository;
import com.yejian.domain.identity.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;

    @Override
    public User findByOpenid(String openid) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenid, openid)
        );
    }

    @Override
    public User findById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User save(User user) {
        userMapper.insert(user);
        return user;
    }

    @Override
    public User update(User user) {
        userMapper.updateById(user);
        return user;
    }

    @Override
    public int countByCommunityId(Long communityId) {
        return Math.toIntExact(userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getCommunityId, communityId)
                        .gt(User::getVerifyLevel, 0)
        ));
    }

    @Override
    public BigDecimal sumAreaByCommunityId(Long communityId) {
        // 聚合查询，使用 mapper XML 或自定义 SQL
        return userMapper.sumAreaByCommunityId(communityId);
    }
}
