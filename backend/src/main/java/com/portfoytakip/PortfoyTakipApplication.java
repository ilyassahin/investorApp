package com.portfoytakip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PortfoyTakipApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortfoyTakipApplication.class, args);
    }
}
