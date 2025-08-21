package com.maeteno.bookkeeping.backend.app.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.r2dbc.core.DatabaseClient;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class DatabaseConfig {

    @Bean
    public ApplicationRunner initializeDatabase(DatabaseClient databaseClient) {
        return args -> {
            log.info("检查数据库表是否存在...");
            
            // 检查users表是否存在
            databaseClient.sql("SELECT 1 FROM information_schema.tables WHERE table_name = 'users'")
                    .fetch()
                    .first()
                    .doOnSuccess(result -> log.info("数据库表已存在，跳过初始化"))
                    .doOnError(error -> log.info("数据库表不存在，需要手动创建表结构"))
                    .onErrorComplete()
                    .subscribe();
        };
    }
}