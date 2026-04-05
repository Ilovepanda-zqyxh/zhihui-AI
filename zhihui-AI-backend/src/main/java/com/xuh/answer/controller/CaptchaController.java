package com.xuh.answer.controller;

import com.xuh.answer.common.BaseResponse;
import com.xuh.answer.common.ErrorCode;
import com.xuh.answer.common.ResultUtils;
import com.xuh.answer.exception.BusinessException;
import com.xuh.answer.model.dto.captcha.CaptchaRequest;
import com.xuh.answer.model.dto.captcha.CaptchaVerifyRequest;
import com.xuh.answer.model.entity.User;
import com.xuh.answer.service.CaptchaService;
import com.xuh.answer.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/captcha")
@Slf4j
public class CaptchaController {

    @Resource
    private CaptchaService captchaService;

    @Resource
    private UserService userService;

    @PostMapping("/generate")
    public BaseResponse<String> generateCaptcha(@RequestBody CaptchaRequest captchaRequest, HttpServletRequest request) {
        if (captchaRequest == null || StringUtils.isBlank(captchaRequest.getOperationType())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        String key = generateKey(loginUser.getId(), captchaRequest.getOperationType());
        String captcha = captchaService.generateCaptcha(key);
        return ResultUtils.success(captcha);
    }

    @PostMapping("/verify")
    public BaseResponse<Boolean> verifyCaptcha(@RequestBody CaptchaVerifyRequest captchaVerifyRequest, HttpServletRequest request) {
        if (captchaVerifyRequest == null || StringUtils.isBlank(captchaVerifyRequest.getCaptcha()) 
                || StringUtils.isBlank(captchaVerifyRequest.getOperationType())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        String key = generateKey(loginUser.getId(), captchaVerifyRequest.getOperationType());
        boolean result = captchaService.verifyCaptcha(key, captchaVerifyRequest.getCaptcha());
        if (!result) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "验证码错误或已过期");
        }
        return ResultUtils.success(true);
    }

    private String generateKey(Long userId, String operationType) {
        return userId + ":" + operationType;
    }
}
