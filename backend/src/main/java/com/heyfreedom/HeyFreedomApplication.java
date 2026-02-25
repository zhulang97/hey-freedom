package com.heyfreedom;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.heyfreedom.mapper")
public class HeyFreedomApplication {
    public static void main(String[] args) {
        SpringApplication.run(HeyFreedomApplication.class, args);
    }
}
