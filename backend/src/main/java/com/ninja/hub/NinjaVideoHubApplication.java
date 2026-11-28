package com.ninja.hub;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.ninja.hub.mapper")
public class NinjaVideoHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(NinjaVideoHubApplication.class, args);
    }
}
