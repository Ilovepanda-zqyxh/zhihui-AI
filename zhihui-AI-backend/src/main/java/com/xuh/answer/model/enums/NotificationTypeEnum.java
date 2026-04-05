package com.xuh.answer.model.enums;

import org.apache.commons.lang3.ObjectUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum NotificationTypeEnum {

    SYSTEM("系统通知", 0),
    REVIEW("审核通知", 1),
    LIKE("点赞通知", 2),
    COMMENT("评论通知", 3);

    private final String text;

    private final int value;

    NotificationTypeEnum(String text, int value) {
        this.text = text;
        this.value = value;
    }

    public static NotificationTypeEnum getEnumByValue(Integer value) {
        if (value == null) {
            return null;
        }
        NotificationTypeEnum[] result = values();
        for (NotificationTypeEnum notificationTypeEnum : result) {
            if (notificationTypeEnum.value == value) {
                return notificationTypeEnum;
            }
        }
        return null;
    }

    public static List<Integer> getValues() {
        return Arrays.stream(values()).map(item -> item.value).collect(Collectors.toList());
    }

    public int getValue() {
        return value;
    }

    public String getText() {
        return text;
    }
}
