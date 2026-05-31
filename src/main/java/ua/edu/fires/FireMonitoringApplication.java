package ua.edu.fires;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FireMonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(FireMonitoringApplication.class, args);
    }
}
