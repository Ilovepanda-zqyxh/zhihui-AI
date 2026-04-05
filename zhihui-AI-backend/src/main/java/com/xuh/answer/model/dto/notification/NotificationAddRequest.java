package com.xuh.answer.model.dto.notification;

import lombok.Data;

import java.io.Serializable;

@Data
public class NotificationAddRequest implements Serializable {

    private Long userId;

    private String title;

    private String content;

    private Integer type;

    private Long relatedId;

    private String relatedType;

    private static final long serialVersionUID = 1L;
}
