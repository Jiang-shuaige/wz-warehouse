package com.wz;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.wz.mapper")
public class WzServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(WzServerApplication.class, args);
    }
}
