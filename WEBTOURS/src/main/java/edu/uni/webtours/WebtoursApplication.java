package edu.uni.webtours;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = "edu.uni.webtours.models") // Đảm bảo đúng package chứa Entity
public class WebtoursApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebtoursApplication.class, args);
    }

}
