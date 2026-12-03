package com.example.taskcollab;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 任务协作管理系统启动类。
 */
@SpringBootApplication
@MapperScan("com.example.taskcollab.mapper")
public class TaskCollabApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskCollabApplication.class, args);
    }
}
