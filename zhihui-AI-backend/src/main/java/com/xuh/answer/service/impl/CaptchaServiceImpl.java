package com.xuh.answer.service.impl;

import com.xuh.answer.service.CaptchaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class CaptchaServiceImpl implements CaptchaService {

    private static final int CAPTCHA_LENGTH = 6;
    private static final long CAPTCHA_EXPIRE_TIME = 5 * 60 * 1000;

    private final Map<String, CaptchaData> captchaStore = new ConcurrentHashMap<>();

    private static class CaptchaData {
        String code;
        long expireTime;

        CaptchaData(String code, long expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }
    }

    @Override
    public String generateCaptcha(String key) {
        SecureRandom random = new SecureRandom();
        StringBuilder captcha = new StringBuilder();
        for (int i = 0; i < CAPTCHA_LENGTH; i++) {
            captcha.append(random.nextInt(10));
        }
        String captchaCode = captcha.toString();
        long expireTime = System.currentTimeMillis() + CAPTCHA_EXPIRE_TIME;
        captchaStore.put(key, new CaptchaData(captchaCode, expireTime));
        log.info("Generated captcha for key: {}, code: {}", key, captchaCode);
        return captchaCode;
    }

    @Override
    public boolean verifyCaptcha(String key, String captcha) {
        if (key == null || captcha == null) {
            return false;
        }
        CaptchaData captchaData = captchaStore.get(key);
        if (captchaData == null) {
            log.warn("Captcha not found for key: {}", key);
            return false;
        }
        if (System.currentTimeMillis() > captchaData.expireTime) {
            captchaStore.remove(key);
            log.warn("Captcha expired for key: {}", key);
            return false;
        }
        boolean result = captchaData.code.equals(captcha);
        if (result) {
            captchaStore.remove(key);
        }
        return result;
    }

    @Override
    public void removeCaptcha(String key) {
        captchaStore.remove(key);
    }
}
