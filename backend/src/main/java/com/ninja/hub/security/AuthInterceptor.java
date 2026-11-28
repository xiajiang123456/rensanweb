package com.ninja.hub.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ninja.hub.dto.ApiResponse;
import com.ninja.hub.service.CacheService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_USERNAME = "currentUsername";
    public static final String ATTR_ROLE = "currentRole";

    private final JwtUtil jwtUtil;
    private final CacheService cacheService;
    private final ObjectMapper mapper;

    public AuthInterceptor(JwtUtil jwtUtil, CacheService cacheService, ObjectMapper mapper) {
        this.jwtUtil = jwtUtil;
        this.cacheService = cacheService;
        this.mapper = mapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            write(response, 401, "请先登录");
            return false;
        }
        String token = header.substring(7).trim();
        if (cacheService.isTokenBlacklisted(token)) {
            write(response, 401, "登录已过期，请重新登录");
            return false;
        }
        Claims claims;
        try {
            claims = jwtUtil.parseClaims(token);
        } catch (Exception e) {
            write(response, 401, "登录凭证无效或已过期");
            return false;
        }
        String username = claims.getSubject();
        String role = claims.get("role", String.class);
        request.setAttribute(ATTR_USERNAME, username);
        request.setAttribute(ATTR_ROLE, role);

        String path = request.getRequestURI();
        if (path.startsWith("/api/admin/") && !"ADMIN".equals(role)) {
            write(response, 403, "无管理员权限");
            return false;
        }
        return true;
    }

    private void write(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(mapper.writeValueAsString(ApiResponse.fail(status, message)));
    }
}
