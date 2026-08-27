
package com.recruit.manage.service;

import com.recruit.manage.common.Result;

public interface AuthService {

    Result<Object> login(String username, String password);

    Result<Object> smsLogin(String phone, String code);

    Result<Object> getSmsCode(String phone);

    Result<Object> resetPwd(String phone, String code, String newPassword);

    Result<Object> logout();

    Result<Object> getUserInfo();

    Result<Object> changePwd(String oldPassword, String newPassword);

    Result<Object> getSecurityInfo();

    Result<Object> sendVerifyCode(String type, String target);

    Result<Object> changePhone(String newPhone, String code);

    Result<Object> changeEmail(String newEmail, String code);

    Result<Object> deactivateAccount(String password);
}
