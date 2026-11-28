package com.ninja.hub.config;

import com.ninja.hub.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private final UserService userService;

    public DataInitializer(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        try {
            userService.ensureSeedUsers();
            log.info("内置账号初始化完成：admin/admin123（管理员），demo/demo123（普通用户）");
        } catch (Exception e) {
            log.warn("内置账号初始化跳过（数据库可能尚未就绪）：{}", e.getMessage());
        }
    }
}
