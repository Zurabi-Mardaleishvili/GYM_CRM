package edu.epam.rd.autotasks.gymcrm;

import edu.epam.rd.autotasks.gymcrm.config.AppConfig;
import edu.epam.rd.autotasks.gymcrm.config.JpaConfig;
import edu.epam.rd.autotasks.gymcrm.config.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

@SpringBootApplication
public class GymCrmApplication {

    public static void main(String[] args) {
        SpringApplication.run(GymCrmApplication.class, args);
    }

}
