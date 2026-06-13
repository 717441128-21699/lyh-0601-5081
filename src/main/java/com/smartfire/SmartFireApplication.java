package com.smartfire;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.smartfire.mapper")
public class SmartFireApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartFireApplication.class, args);
    }
}
