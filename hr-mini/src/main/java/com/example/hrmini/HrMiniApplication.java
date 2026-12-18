package com.example.hrmini;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа приложения «Информационно-справочная система отдела кадров».
 * 应用入口——「企业人事信息查询系统」。
 */
@SpringBootApplication
// @SpringBootApplication — точка входа: автоконфигурация + сканирование пакета com.example.hrmini
// @SpringBootApplication — 入口：自动配置 + 扫描 com.example.hrmini 包
public class HrMiniApplication {

    public static void main(String[] args) {
        SpringApplication.run(HrMiniApplication.class, args);
    }
}
