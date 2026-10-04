package com.jobverify;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class JobVerifyApplication {
    public static void main(String[] args) {
        SpringApplication.run(JobVerifyApplication.class, args);
    }
}
