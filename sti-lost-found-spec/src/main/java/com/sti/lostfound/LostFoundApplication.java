package com.sti.lostfound;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starting point of the application. Run this class (or use mvn spring-boot:run)
 * to start the web server on port 8080.
 * Spring scans every class under com.sti.lostfound and connects them together.
 */
@SpringBootApplication
public class LostFoundApplication {

    /** Starts Spring Boot. */
    public static void main(String[] args) {
        SpringApplication.run(LostFoundApplication.class, args);
    }
}
