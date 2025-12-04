package edu.epam.rd.autotasks.gymcrm;

import edu.epam.rd.autotasks.gymcrm.config.AppConfig;
import edu.epam.rd.autotasks.gymcrm.config.JpaConfig;
import edu.epam.rd.autotasks.gymcrm.config.SecurityConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class GymCrmApplication {

    public static void main(String[] args) {

        try(AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
                AppConfig.class, JpaConfig.class, SecurityConfig.class
        )) {
            System.out.println("Spring Core App Started Successfully!");
        }

    }


    // Expose factory method for tests to obtain an application context
    public static AnnotationConfigApplicationContext createApplicationContext(Class<?>... configClasses) {
        // Default to SecurityConfig if nothing specified to keep tests lightweight
        if (configClasses == null || configClasses.length == 0) {
            return new AnnotationConfigApplicationContext(SecurityConfig.class);
        }
        return new AnnotationConfigApplicationContext(configClasses);
    }

}
