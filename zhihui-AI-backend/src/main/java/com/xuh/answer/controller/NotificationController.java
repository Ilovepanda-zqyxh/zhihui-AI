package com.xuh.answer.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuh.answer.common.BaseResponse;
import com.xuh.answer.common.ErrorCode;
import com.xuh.answer.common.ResultUtils;
import com.xuh.answer.exception.BusinessException;
import com.xuh.answer.exception.ThrowUtils;
import com.xuh.answer.model.dto.notification.NotificationQueryRequest;
import com.xuh.answer.model.entity.Notification;
import com.xuh.answer.model.entity.User;
import com.xuh.answer.service.NotificationService;
import com.xuh.answer.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/notification")
@Slf4j
public class NotificationController {

    @Resource
    private NotificationService notificationService;

    @Resource
    private UserService userService;

    @PostMapping("/list")
    public BaseResponse<Page<Notification>> getMyNotifications(@RequestBody NotificationQueryRequest queryRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Page<Notification> page = notificationService.getMyNotifications(queryRequest, loginUser.getId());
        return ResultUtils.success(page);
    }

    @GetMapping("/unread/count")
    public BaseResponse<Long> getUnreadCount(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        long count = notificationService.getUnreadCount(loginUser.getId());
        return ResultUtils.success(count);
    }

    @PostMapping("/read/{id}")
    public BaseResponse<Boolean> markAsRead(@PathVariable Long id, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        notificationService.markAsRead(id, loginUser.getId());
        return ResultUtils.success(true);
    }

    @PostMapping("/read/all")
    public BaseResponse<Boolean> markAllAsRead(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        notificationService.markAllAsRead(loginUser.getId());
        return ResultUtils.success(true);
    }

    @DeleteMapping("/{id}")
    public BaseResponse<Boolean> deleteNotification(@PathVariable Long id, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        notificationService.deleteNotification(id, loginUser.getId());
        return ResultUtils.success(true);
    }
}
