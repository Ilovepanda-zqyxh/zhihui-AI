package com.xuh.answer.model.dto.statistic;

import lombok.Data;

/**
 * App 用户提交答案书统�?
 */
@Data
public class AppAnswerCountDTO {

    private Long appId;

    /**
     * 用户提交答案�?
     */
    private Long answerCount;
}