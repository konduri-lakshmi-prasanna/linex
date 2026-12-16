
package com.linex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LinexApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                LinexApplication.class, args);
    }
}
