package com.xuh.answer.model.dto.user;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserUpdatePasswordRequest implements Serializable {

    private String oldPassword;

    private String newPassword;

    private String checkPassword;

    private String captcha;

    private static final long serialVersionUID = 1L;
}
