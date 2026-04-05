package com.xuh.answer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xuh.answer.exception.BusinessException;
import com.xuh.answer.common.ErrorCode;
import com.xuh.answer.exception.ThrowUtils;
import com.xuh.answer.model.dto.notification.NotificationAddRequest;
import com.xuh.answer.model.dto.notification.NotificationQueryRequest;
import com.xuh.answer.model.entity.Notification;
import com.xuh.answer.mapper.NotificationMapper;
import com.xuh.answer.model.enums.NotificationTypeEnum;
import com.xuh.answer.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification>
        implements NotificationService {

    @Override
    public void sendNotification(NotificationAddRequest notificationAddRequest) {
        if (notificationAddRequest == null || notificationAddRequest.getUserId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Notification notification = new Notification();
        notification.setUserId(notificationAddRequest.getUserId());
        notification.setTitle(notificationAddRequest.getTitle());
        notification.setContent(notificationAddRequest.getContent());
        notification.setType(notificationAddRequest.getType());
        notification.setRelatedId(notificationAddRequest.getRelatedId());
        notification.setRelatedType(notificationAddRequest.getRelatedType());
        notification.setIsRead(0);
        notification.setCreateTime(new Date());
        boolean result = this.save(notification);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "发送通知失败");
    }

    @Override
    public void sendNotification(Long userId, String title, String content, Integer type, Long relatedId,
            String relatedType) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setRelatedId(relatedId);
        notification.setRelatedType(relatedType);
        notification.setIsRead(0);
        notification.setCreateTime(new Date());
        boolean result = this.save(notification);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "发送通知失败");
    }

    @Override
    public Page<Notification> getMyNotifications(NotificationQueryRequest queryRequest, Long userId) {
        if (queryRequest == null) {
            queryRequest = new NotificationQueryRequest();
        }
        int current = queryRequest.getCurrent() != null ? queryRequest.getCurrent() : 1;
        int pageSize = queryRequest.getPageSize() != null ? queryRequest.getPageSize() : 10;
        QueryWrapper<Notification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId);
        if (queryRequest.getType() != null) {
            queryWrapper.eq("type", queryRequest.getType());
        }
        if (queryRequest.getIsRead() != null) {
            queryWrapper.eq("isRead", queryRequest.getIsRead());
        }
        queryWrapper.orderByDesc("createTime");
        return this.page(new Page<>(current, pageSize), queryWrapper);
    }

    @Override
    public long getUnreadCount(Long userId) {
        QueryWrapper<Notification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId);
        queryWrapper.eq("isRead", 0);
        return this.count(queryWrapper);
    }

    @Override
    public void markAsRead(Long id, Long userId) {
        Notification notification = this.getById(id);
        ThrowUtils.throwIf(notification == null, ErrorCode.NOT_FOUND_ERROR, "通知不存在");
        ThrowUtils.throwIf(!notification.getUserId().equals(userId), ErrorCode.NO_AUTH_ERROR);
        notification.setIsRead(1);
        boolean result = this.updateById(notification);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
    }

    @Override
    public void markAllAsRead(Long userId) {
        QueryWrapper<Notification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId);
        queryWrapper.eq("isRead", 0);
        Notification updateNotification = new Notification();
        updateNotification.setIsRead(1);
        this.update(updateNotification, queryWrapper);
    }

    @Override
    public void deleteNotification(Long id, Long userId) {
        Notification notification = this.getById(id);
        ThrowUtils.throwIf(notification == null, ErrorCode.NOT_FOUND_ERROR, "通知不存在");
        ThrowUtils.throwIf(!notification.getUserId().equals(userId), ErrorCode.NO_AUTH_ERROR);
        boolean result = this.removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
    }
}
