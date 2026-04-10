package com.yejian.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 业鉴后端服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.yejian")
public class YejianApplication {

    public static void main(String[] args) {
        SpringApplication.run(YejianApplication.class, args);
        System.out.println("""
                
                ========================================
                  业鉴后端服务启动成功！
                  明镜高鉴，业主当家
                ========================================
                """);
    }
}
