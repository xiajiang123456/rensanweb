package com.ninja.hub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ninja.hub.entity.User;
import com.ninja.hub.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User findByUsername(String username) {
        if (username == null || username.isBlank()) return null;
        LambdaQueryWrapper<User> qw = Wrappers.lambdaQuery();
        qw.eq(User::getUsername, username.trim());
        return userMapper.selectOne(qw);
    }

    public boolean checkPassword(User user, String rawPassword) {
        return user != null && rawPassword != null && encoder.matches(rawPassword, user.getPassword());
    }

    public User register(String username, String password, String nickname) {
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(encoder.encode(password));
        user.setNickname(nickname == null || nickname.isBlank() ? username.trim() : nickname.trim());
        user.setRole("USER");
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }

    public List<User> list() {
        LambdaQueryWrapper<User> qw = Wrappers.lambdaQuery();
        qw.orderByDesc(User::getId);
        return userMapper.selectList(qw);
    }

    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    /** 首次启动时写入内置账号，密码使用 BCrypt 加密 */
    public void ensureSeedUsers() {
        if (userMapper.selectCount(null) > 0) return;
        create("admin", "admin123", "站点管理员", "ADMIN");
        create("demo", "demo123", "体验用户", "USER");
    }

    private void create(String username, String rawPassword, String nickname, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(rawPassword));
        user.setNickname(nickname);
        user.setRole(role);
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
    }
}
