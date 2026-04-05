package com.xuh.answer.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@TableName(value = "zh_notification")
@Data
public class Notification implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private String title;

    private String content;

    private Integer type;

    private Integer isRead;

    private Long relatedId;

    private String relatedType;

    private Date createTime;

    private static final long serialVersionUID = 1L;
}
