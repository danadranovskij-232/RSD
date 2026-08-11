package com.example.pz12dranovskiy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class Pz12DranovskiyApplication {

    public static void main(String[] args) {
        SpringApplication.run(Pz12DranovskiyApplication.class, args);
    }

}
