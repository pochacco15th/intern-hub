package com.ai.internhub.controller;

import com.ai.internhub.common.Result;
import com.ai.internhub.dto.LoginRequest;
import com.ai.internhub.dto.LoginResponse;
import com.ai.internhub.dto.RegisterRequest;
import com.ai.internhub.dto.UserVO;
import com.ai.internhub.security.SecurityUtil;
import com.ai.internhub.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(authService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    /** 查看当前登录用户（需要在请求头带 Authorization: Bearer <token>） */
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(authService.me(SecurityUtil.currentUser()));
    }
}
