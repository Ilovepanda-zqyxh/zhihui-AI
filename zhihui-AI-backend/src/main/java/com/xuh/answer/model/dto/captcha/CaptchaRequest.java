package com.xuh.answer.model.dto.captcha;

import lombok.Data;

import java.io.Serializable;

@Data
public class CaptchaRequest implements Serializable {

    private String operationType;

    private static final long serialVersionUID = 1L;
}
