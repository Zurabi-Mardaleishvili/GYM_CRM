package edu.epam.rd.autotasks.gymcrm;

import edu.epam.rd.autotasks.gymcrm.config.AppConfig;
import edu.epam.rd.autotasks.gymcrm.config.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

//@SpringBootApplication
public class GymCrmApplication {

    public static void main(String[] args) {
//        SpringApplication.run(GymCrmApplication.class, args);

        // Manually load the Spring context and run the application
        // Triggering database initialization and seeding
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
                AppConfig.class, SecurityConfig.class
        );

        System.out.println("Spring Core App Started Successfully!");

        context.close();
    }

}
