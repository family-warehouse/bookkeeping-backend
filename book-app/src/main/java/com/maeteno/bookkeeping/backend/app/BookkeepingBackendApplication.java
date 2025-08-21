package com.maeteno.bookkeeping.backend.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.maeteno.bookkeeping.backend.core",
    "com.maeteno.bookkeeping.backend.api", 
    "com.maeteno.bookkeeping.backend.app",
    "com.maeteno.bookkeeping.backend.ai"
})
@EnableR2dbcRepositories(basePackages = "com.maeteno.bookkeeping.backend.core.repository")
public class BookkeepingBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookkeepingBackendApplication.class, args);
    }

}
