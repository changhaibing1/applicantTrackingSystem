
package com.recruit.manage.controller;

import com.recruit.manage.common.Result;
import com.recruit.manage.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<Object> login(@RequestBody Map<String, String> params) {
        return authService.login(params.get("username"), params.get("password"));
    }

    @PostMapping("/smsCode")
    public Result<Object> getSmsCode(@RequestBody Map<String, String> params) {
        return authService.getSmsCode(params.get("phone"));
    }

    @PostMapping("/smsLogin")
    public Result<Object> smsLogin(@RequestBody Map<String, String> params) {
        return authService.smsLogin(params.get("phone"), params.get("code"));
    }

    @PostMapping("/resetPwd")
    public Result<Object> resetPwd(@RequestBody Map<String, String> params) {
        return authService.resetPwd(params.get("phone"), params.get("code"), params.get("newPassword"));
    }

    @GetMapping("/logout")
    public Result<Object> logout() {
        return authService.logout();
    }

    @GetMapping("/user/info")
    public Result<Object> getUserInfo() {
        return authService.getUserInfo();
    }

    @PostMapping("/user/changePwd")
    public Result<Object> changePwd(@RequestBody Map<String, String> params) {
        return authService.changePwd(params.get("oldPassword"), params.get("newPassword"));
    }

    @GetMapping("/user/security")
    public Result<Object> getSecurityInfo() {
        return authService.getSecurityInfo();
    }

    @PostMapping("/user/sendCode")
    public Result<Object> sendVerifyCode(@RequestBody Map<String, String> params) {
        return authService.sendVerifyCode(params.get("type"), params.get("target"));
    }

    @PostMapping("/user/changePhone")
    public Result<Object> changePhone(@RequestBody Map<String, String> params) {
        return authService.changePhone(params.get("phone"), params.get("code"));
    }

    @PostMapping("/user/changeEmail")
    public Result<Object> changeEmail(@RequestBody Map<String, String> params) {
        return authService.changeEmail(params.get("email"), params.get("code"));
    }

    @PostMapping("/user/deactivate")
    public Result<Object> deactivateAccount(@RequestBody Map<String, String> params) {
        return authService.deactivateAccount(params.get("password"));
    }
}
