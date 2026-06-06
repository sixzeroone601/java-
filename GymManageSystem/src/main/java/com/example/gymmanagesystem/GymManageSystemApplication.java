package com.example.gymmanagesystem;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.gymmanagesystem.mapper")
public class GymManageSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(GymManageSystemApplication.class, args);
    }

}
