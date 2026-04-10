package com.yejian.domain.identity.application;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.yejian.common.core.exception.BusinessException;
import com.yejian.domain.identity.api.dto.*;
import com.yejian.domain.identity.domain.entity.Community;
import com.yejian.domain.identity.domain.entity.User;
import com.yejian.domain.identity.domain.repository.UserRepository;
import com.yejian.domain.identity.infrastructure.persistence.mapper.CommunityMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证应用服务：编排登录、核验用例
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthApplicationService {

    private final UserRepository userRepository;
    private final CommunityMapper communityMapper;
    // 微信小程序服务注入（由 yejian-common-wx 提供）
    // private final WxMaService wxMaService;

    /**
     * 微信登录
     * 1. 用 code 换取 openid + session_key
     * 2. 查找或创建用户
     * 3. 签发 Sa-Token
     */
    @Transactional
    public LoginResponse wxLogin(String code) {
        // TODO: 调用微信 code2session API 获取 openid 和 session_key
        // JsCode2SessionResult session = wxMaService.getUserService()
        //         .getSessionInfo(code);
        // String openid = session.getOpenid();
        // String sessionKey = session.getSessionKey();

        // 开发阶段：模拟返回
        String openid = "dev_openid_" + code;
        String sessionKey = "dev_session_key";

        User user = userRepository.findByOpenid(openid);
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setSessionKey(sessionKey);
            user.setRole("owner");
            user.setVerifyLevel(0);
            user.setName("新用户");
            userRepository.save(user);
            log.info("新用户注册: openid={}", openid);
        } else {
            user.setSessionKey(sessionKey);
            userRepository.update(user);
        }

        // Sa-Token 登录
        StpUtil.login(user.getId());
        StpUtil.getSession().set("communityId", user.getCommunityId());
        StpUtil.getSession().set("role", user.getRole());
        StpUtil.getSession().set("verifyLevel", user.getVerifyLevel());

        String communityName = null;
        if (user.getCommunityId() != null) {
            Community community = communityMapper.selectById(user.getCommunityId());
            if (community != null) {
                communityName = community.getName();
            }
        }

        return LoginResponse.builder()
                .token(StpUtil.getTokenValue())
                .openid(user.getOpenid())
                .name(user.getName())
                .role(user.getRole())
                .verifyLevel(user.getVerifyLevel())
                .communityId(user.getCommunityId())
                .communityName(communityName)
                .building(user.getBuilding())
                .area(user.getArea())
                .build();
    }

    /**
     * L1 核验：手机号验证
     * 解密微信获取的手机号，绑定到用户
     */
    @Transactional
    public void verifyPhone(Long userId, String encryptedData, String iv) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        // TODO: 使用 session_key 解密微信手机号
        // WxMaPhoneNumberInfo phoneInfo = wxMaService.getUserService()
        //         .getPhoneNoInfo(user.getSessionKey(), encryptedData, iv);
        // String phone = phoneInfo.getPhoneNumber();

        // 开发阶段：模拟
        String phone = "138****1234";

        user.setPhone(phone);
        user.setPhoneEncrypted(phone); // TODO: 加密存储
        user.setVerifyLevel(Math.max(user.getVerifyLevel(), 1));
        userRepository.update(user);

        StpUtil.getSession().set("verifyLevel", user.getVerifyLevel());
        log.info("用户L1核验通过: userId={}, phone={}", userId, phone);
    }

    /**
     * L2 核验：房产信息验证
     * 匹配楼栋+面积，绑定社区
     */
    @Transactional
    public void verifyProperty(Long userId, Long communityId, String building,
                               java.math.BigDecimal area, String propertyCertNo) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (user.getVerifyLevel() < 1) {
            throw BusinessException.badRequest("请先完成L1手机号核验");
        }

        // TODO: 房产信息校验（对接房产数据源或人工审核）
        Community community = communityMapper.selectById(communityId);
        if (community == null) {
            throw BusinessException.notFound("社区不存在");
        }

        user.setCommunityId(communityId);
        user.setBuilding(building);
        user.setArea(area);
        user.setVerifyLevel(Math.max(user.getVerifyLevel(), 2));
        if (StrUtil.isNotBlank(propertyCertNo)) {
            user.setPropertyCertStatus("已认证");
        }
        userRepository.update(user);

        StpUtil.getSession().set("communityId", communityId);
        StpUtil.getSession().set("verifyLevel", user.getVerifyLevel());
        log.info("用户L2核验通过: userId={}, communityId={}, building={}", userId, communityId, building);
    }

    /**
     * L3 核验：人脸识别
     * 调用微信人脸核身接口
     */
    @Transactional
    public void verifyFace(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (user.getVerifyLevel() < 2) {
            throw BusinessException.badRequest("请先完成L2房产信息核验");
        }
        // TODO: 调用微信人脸核身 API
        user.setVerifyLevel(Math.max(user.getVerifyLevel(), 3));
        userRepository.update(user);

        StpUtil.getSession().set("verifyLevel", user.getVerifyLevel());
        log.info("用户L3核验通过: userId={}", userId);
    }

    /**
     * L4 核验：线下核验
     * 由业委会/物业管理员确认
     */
    @Transactional
    public void verifyOffline(Long userId, Long operatorId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (user.getVerifyLevel() < 3) {
            throw BusinessException.badRequest("请先完成L3人脸识别核验");
        }
        user.setVerifyLevel(4);
        userRepository.update(user);

        StpUtil.getSession().set("verifyLevel", user.getVerifyLevel());
        log.info("用户L4线下核验通过: userId={}, operatorId={}", userId, operatorId);
    }

    /**
     * 获取当前用户信息
     */
    public LoginResponse getCurrentUser() {
        long userId = StpUtil.getLoginIdAsLong();
        User user = userRepository.findById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        String communityName = null;
        if (user.getCommunityId() != null) {
            Community community = communityMapper.selectById(user.getCommunityId());
            if (community != null) {
                communityName = community.getName();
            }
        }

        return LoginResponse.builder()
                .token(StpUtil.getTokenValue())
                .openid(user.getOpenid())
                .name(user.getName())
                .role(user.getRole())
                .verifyLevel(user.getVerifyLevel())
                .communityId(user.getCommunityId())
                .communityName(communityName)
                .building(user.getBuilding())
                .area(user.getArea())
                .build();
    }
}
