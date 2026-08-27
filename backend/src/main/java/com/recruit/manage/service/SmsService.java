package com.recruit.manage.service;

import com.recruit.manage.common.Result;

public interface SmsService {

    Result<Object> sendSmsCode(String phone);

    boolean verifySmsCode(String phone, String code);
}