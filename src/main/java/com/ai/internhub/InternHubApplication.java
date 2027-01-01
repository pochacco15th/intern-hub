package com.ai.internhub;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@MapperScan("com.ai.internhub.mapper")
@SpringBootApplication
public class InternHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(InternHubApplication.class, args);
    }
}
