package com.xuh.answer.model.dto.captcha;

import lombok.Data;

import java.io.Serializable;

@Data
public class CaptchaVerifyRequest implements Serializable {

    private String captcha;

    private String operationType;

    private static final long serialVersionUID = 1L;
}
