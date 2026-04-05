package com.xuh.answer.model.dto.app;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AppBatchReviewRequest implements Serializable {

    private List<Long> ids;

    private Integer reviewStatus;

    private String reviewMessage;

    private static final long serialVersionUID = 1L;
}
