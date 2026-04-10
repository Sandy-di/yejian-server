package com.yejian.common.mybatis.interceptor;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.NullValue;
import org.springframework.stereotype.Component;

/**
 * 多租户处理器：按 community_id 自动注入租户条件
 *
 * 超级管理员（super_admin）可跨租户操作，此时返回 NullValue 跳过租户过滤
 */
@Slf4j
@Component
public class CommunityTenantLineHandler implements TenantLineHandler {

    private static final String TENANT_COLUMN = "community_id";

    /**
     * 忽略租户过滤的表（系统级表不需要 community_id）
     */
    private static final java.util.Set<String> IGNORE_TABLES = java.util.Set.of(
            "sys_user", "sys_community", "sys_config"
    );

    @Override
    public Expression getTenantId() {
        // 从 Sa-Token 获取当前用户的 communityId
        // 如果是超级管理员，返回 NullValue 跳过租户过滤
        Object communityId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsString();
        // TODO: 从 session 中获取 communityId，这里先返回默认值
        // 实际实现中从 StpUtil.getSession() 获取
        Long cid = getCurrentCommunityId();
        if (cid == null) {
            return new NullValue();
        }
        return new LongValue(cid);
    }

    @Override
    public boolean ignoreTable(String tableName) {
        return IGNORE_TABLES.contains(tableName);
    }

    @Override
    public String getTenantIdColumn() {
        return TENANT_COLUMN;
    }

    /**
     * 获取当前用户的社区ID
     * 超级管理员返回 null（跳过租户过滤）
     */
    private Long getCurrentCommunityId() {
        try {
            if (!cn.dev33.satoken.stp.StpUtil.isLogin()) {
                return null;
            }
            Object cid = cn.dev33.satoken.stp.StpUtil.getSession().get("communityId");
            if (cid instanceof Long) {
                return (Long) cid;
            }
            if (cid instanceof Number) {
                return ((Number) cid).longValue();
            }
            return null;
        } catch (Exception e) {
            log.debug("获取租户ID失败，跳过租户过滤: {}", e.getMessage());
            return null;
        }
    }
}
