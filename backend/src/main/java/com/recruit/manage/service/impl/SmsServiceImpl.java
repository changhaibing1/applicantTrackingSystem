package com.recruit.manage.service.impl;

import com.recruit.manage.common.Result;
import com.recruit.manage.service.SmsService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.Random;

@Service
public class SmsServiceImpl implements SmsService {

    private final Map<String, SmsCodeInfo> smsCodeCache = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final Random random = new Random();

    private static class SmsCodeInfo {
        String code;
        long expireTime;

        SmsCodeInfo(String code, long expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }
    }

    @Override
    public Result<Object> sendSmsCode(String phone) {
        String code = generateCode();
        long expireTime = System.currentTimeMillis() + 5 * 60 * 1000;
        
        smsCodeCache.put(phone, new SmsCodeInfo(code, expireTime));
        
        scheduler.schedule(() -> {
            smsCodeCache.remove(phone);
        }, 5, TimeUnit.MINUTES);

        System.out.println("【短信验证码】手机号: " + phone + ", 验证码: " + code);
        
        return Result.success("验证码已发送");
    }

    @Override
    public boolean verifySmsCode(String phone, String code) {
        SmsCodeInfo info = smsCodeCache.get(phone);
        if (info == null) {
            return false;
        }
        if (System.currentTimeMillis() > info.expireTime) {
            smsCodeCache.remove(phone);
            return false;
        }
        return info.code.equals(code);
    }

    private String generateCode() {
        return "123456";
    }
}