package com.xuh.answer.service;

import java.util.Map;

public interface CaptchaService {

    String generateCaptcha(String key);

    boolean verifyCaptcha(String key, String captcha);

    void removeCaptcha(String key);
}
