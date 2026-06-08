package ua.edu.fires;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import ua.edu.fires.scheduler.FireDataSyncScheduler;

@SpringBootApplication
@EnableScheduling
public class FireMonitoringApplication {

    public static void main(String[] args) {
        SpringApplication.run(FireMonitoringApplication.class, args);
    }

//
//    @Bean
//    CommandLineRunner run(FireDataSyncScheduler scheduler) {
//        return args -> scheduler.syncFireData();
//    }
}
