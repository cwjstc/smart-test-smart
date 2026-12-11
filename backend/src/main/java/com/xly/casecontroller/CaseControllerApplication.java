package com.xly.casecontroller;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 应用启动入口，负责加载 Spring Boot 上下文与 Mapper 扫描。
 */
@SpringBootApplication
@MapperScan("com.xly.casecontroller.mapper")
public class CaseControllerApplication {

    /**
     * 启动应用。
     */
    public static void main(String[] args) {
        SpringApplication.run(CaseControllerApplication.class, args);
    }

}
