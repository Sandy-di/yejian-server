package com.yejian.domain.repair.application;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yejian.common.core.exception.BusinessException;
import com.yejian.domain.identity.domain.entity.User;
import com.yejian.domain.identity.domain.repository.UserRepository;
import com.yejian.domain.repair.api.dto.CreateWorkOrderRequest;
import com.yejian.domain.repair.api.dto.RateWorkOrderRequest;
import com.yejian.domain.repair.domain.entity.WorkOrder;
import com.yejian.domain.repair.infrastructure.persistence.mapper.WorkOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 报修工单应用服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RepairApplicationService {

    private final WorkOrderMapper workOrderMapper;
    private final UserRepository userRepository;

    /**
     * 创建工单
     */
    @Transactional
    public WorkOrder createOrder(CreateWorkOrderRequest request) {
        long userId = StpUtil.getLoginIdAsLong();
        User user = userRepository.findById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (user.getVerifyLevel() < 1) {
            throw BusinessException.forbidden("需至少L1核验等级才能报修");
        }

        WorkOrder order = new WorkOrder();
        order.setOrderNo("W" + System.currentTimeMillis());
        order.setTitle(request.getTitle());
        order.setCategory(request.getCategory());
        order.setStatus("submitted");
        order.setDescription(request.getDescription());
        order.setImages(request.getImages());
        order.setVoice(request.getVoice());
        order.setAppointmentTime(request.getAppointmentTime());
        order.setSlaStart(LocalDateTime.now());
        order.setOwnerName(user.getName());
        order.setOwnerPhone(user.getPhone());
        order.setBuilding(user.getBuilding());
        order.setCommunityId(user.getCommunityId());
        order.setOwnerId(userId);

        workOrderMapper.insert(order);
        log.info("工单已创建: orderId={}, title={}", order.getId(), order.getTitle());
        return order;
    }

    /**
     * 查询工单列表
     */
    public Page<WorkOrder> listOrders(Long communityId, String status, int page, int size) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(communityId != null, WorkOrder::getCommunityId, communityId)
                .eq(status != null, WorkOrder::getStatus, status)
                .orderByDesc(WorkOrder::getCreateTime);
        return workOrderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 查询我的工单
     */
    public Page<WorkOrder> listMyOrders(int page, int size) {
        long userId = StpUtil.getLoginIdAsLong();
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getOwnerId, userId)
                .orderByDesc(WorkOrder::getCreateTime);
        return workOrderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 工单详情
     */
    public WorkOrder getOrderDetail(Long orderId) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.notFound("工单不存在");
        }
        return order;
    }

    /**
     * 接单（物业人员）
     */
    @Transactional
    public void acceptOrder(Long orderId) {
        long userId = StpUtil.getLoginIdAsLong();
        User user = userRepository.findById(userId);
        if (user == null || !"property".equals(user.getRole())) {
            throw BusinessException.forbidden("仅物业人员可接单");
        }

        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.notFound("工单不存在");
        }
        if (!"submitted".equals(order.getStatus())) {
            throw BusinessException.badRequest("工单状态不可接单");
        }

        order.setStatus("accepted");
        order.setAcceptTime(LocalDateTime.now());
        order.setStaffId(userId);
        order.setStaffName(user.getName());
        order.setStaffPhone(user.getPhone());
        workOrderMapper.updateById(order);
        log.info("工单已接单: orderId={}, staffId={}", orderId, userId);
    }

    /**
     * 开始处理
     */
    @Transactional
    public void startProcessing(Long orderId) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) throw BusinessException.notFound("工单不存在");
        if (!"accepted".equals(order.getStatus())) throw BusinessException.badRequest("工单状态不可开始处理");
        order.setStatus("processing");
        workOrderMapper.updateById(order);
    }

    /**
     * 提交验收
     */
    @Transactional
    public void submitForCheck(Long orderId) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) throw BusinessException.notFound("工单不存在");
        if (!"processing".equals(order.getStatus())) throw BusinessException.badRequest("工单状态不可提交验收");
        order.setStatus("pending_check");
        workOrderMapper.updateById(order);
    }

    /**
     * 业主评价验收
     */
    @Transactional
    public void rateOrder(Long orderId, RateWorkOrderRequest request) {
        long userId = StpUtil.getLoginIdAsLong();
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) throw BusinessException.notFound("工单不存在");
        if (!"pending_check".equals(order.getStatus())) throw BusinessException.badRequest("工单状态不可评价");
        if (!order.getOwnerId().equals(userId)) throw BusinessException.forbidden("仅工单业主可评价");

        order.setRating(request.getRating());
        order.setComment(request.getComment());
        order.setStatus("completed");
        workOrderMapper.updateById(order);
        log.info("工单已评价: orderId={}, rating={}", orderId, request.getRating());
    }
}
