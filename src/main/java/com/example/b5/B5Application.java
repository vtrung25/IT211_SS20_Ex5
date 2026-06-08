package com.example.b5;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.example.b5.client")
public class B5Application {

    public static void main(String[] args) {
        SpringApplication.run(B5Application.class, args);
    }

}
