
package com.recruit.manage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.recruit.manage.mapper")
public class RecruitManageApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecruitManageApplication.class, args);
    }
}
