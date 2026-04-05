package com.xuh.answer.model.dto.notification;

import lombok.Data;

import java.io.Serializable;

@Data
public class NotificationQueryRequest implements Serializable {

    private Integer type;

    private Integer isRead;

    private Integer current;

    private Integer pageSize;

    private static final long serialVersionUID = 1L;
}
