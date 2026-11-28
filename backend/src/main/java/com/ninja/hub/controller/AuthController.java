package com.ninja.hub.controller;

import com.ninja.hub.dto.ApiResponse;
import com.ninja.hub.dto.LoginRequest;
import com.ninja.hub.dto.LoginResponse;
import com.ninja.hub.dto.RegisterRequest;
import com.ninja.hub.entity.User;
import com.ninja.hub.security.AuthInterceptor;
import com.ninja.hub.security.JwtUtil;
import com.ninja.hub.service.CacheService;
import com.ninja.hub.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final CacheService cacheService;

    public AuthController(UserService userService, JwtUtil jwtUtil, CacheService cacheService) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.cacheService = cacheService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        User user = userService.findByUsername(request.username());
        if (!userService.checkPassword(user, request.password())) {
            return ApiResponse.fail("账号或密码错误");
        }
        String token = jwtUtil.generateToken(user);
        return ApiResponse.ok(new LoginResponse(token, user.getUsername(), user.getNickname(), user.getRole()));
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestBody RegisterRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            return ApiResponse.fail("账号不能为空");
        }
        if (request.password() == null || request.password().length() < 6) {
            return ApiResponse.fail("密码至少需要 6 位");
        }
        if (userService.findByUsername(request.username()) != null) {
            return ApiResponse.fail("账号已存在");
        }
        userService.register(request.username(), request.password(), request.nickname());
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, String>> me(HttpServletRequest request) {
        Map<String, String> data = new HashMap<>();
        data.put("username", String.valueOf(request.getAttribute(AuthInterceptor.ATTR_USERNAME)));
        data.put("role", String.valueOf(request.getAttribute(AuthInterceptor.ATTR_ROLE)));
        return ApiResponse.ok(data);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            cacheService.blacklistToken(token, jwtUtil.remainingSeconds(token));
        }
        return ApiResponse.ok();
    }
}
