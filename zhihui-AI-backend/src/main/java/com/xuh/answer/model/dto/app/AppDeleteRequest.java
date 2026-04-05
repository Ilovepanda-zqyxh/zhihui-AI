package com.xuh.answer.model.dto.app;

import lombok.Data;

import java.io.Serializable;

@Data
public class AppDeleteRequest implements Serializable {

    private Long id;

    private String captcha;

    private static final long serialVersionUID = 1L;
}
