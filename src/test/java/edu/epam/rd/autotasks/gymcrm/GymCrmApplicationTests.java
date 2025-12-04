package edu.epam.rd.autotasks.gymcrm;

import edu.epam.rd.autotasks.gymcrm.config.SecurityConfig;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GymCrmApplicationTests {

}
