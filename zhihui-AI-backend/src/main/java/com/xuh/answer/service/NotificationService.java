package com.xuh.answer.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xuh.answer.model.dto.notification.NotificationAddRequest;
import com.xuh.answer.model.dto.notification.NotificationQueryRequest;
import com.xuh.answer.model.entity.Notification;

public interface NotificationService extends IService<Notification> {

    void sendNotification(NotificationAddRequest notificationAddRequest);

    void sendNotification(Long userId, String title, String content, Integer type, Long relatedId, String relatedType);

    Page<Notification> getMyNotifications(NotificationQueryRequest queryRequest, Long userId);

    long getUnreadCount(Long userId);

    void markAsRead(Long id, Long userId);

    void markAllAsRead(Long userId);

    void deleteNotification(Long id, Long userId);
}
