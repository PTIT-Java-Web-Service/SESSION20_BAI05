package com.re.ss19;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Ss19Application {

    public static void main(String[] args) {
        SpringApplication.run(Ss19Application.class, args);
    }

}
