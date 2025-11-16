package edu.epam.rd.autotasks.gymcrm;

import edu.epam.rd.autotasks.gymcrm.config.SecurityConfig;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GymCrmApplicationTests {

    private AnnotationConfigApplicationContext context;

    @BeforeAll
    void initContext() {
        context = GymCrmApplication.createApplicationContext(SecurityConfig.class);
    }

    @AfterAll
    void closeContext() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    @Order(1)
    void contextStarts() {
        Assertions.assertNotNull(context);
    }

    @Test
    @Order(2)
    void passwordEncoderBeanExists() {
        PasswordEncoder encoder = context.getBean(PasswordEncoder.class);
        Assertions.assertNotNull(encoder);
    }

    @Test
    @Order(3)
    void factoryMethodCreatesContextWithDefaults() {
        try (AnnotationConfigApplicationContext ctx = GymCrmApplication.createApplicationContext()) {
            Assertions.assertNotNull(ctx);
            PasswordEncoder encoder = ctx.getBean(PasswordEncoder.class);
            Assertions.assertNotNull(encoder);
        }
    }
}
