package ru.altgtu.spisok;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling

public class SpisokVuzovApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpisokVuzovApplication.class, args);
    }
}