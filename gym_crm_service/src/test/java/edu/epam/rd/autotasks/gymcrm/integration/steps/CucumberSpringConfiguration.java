package edu.epam.rd.autotasks.gymcrm.integration.steps;

import edu.epam.rd.autotasks.gymcrm.GymCrmApplication;
import edu.epam.rd.autotasks.gymcrm.service.WorkloadService;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@CucumberContextConfiguration
@SpringBootTest(classes = GymCrmApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("integration-test")
public class CucumberSpringConfiguration {

    // Replaces the real WorkloadService with a Mockito mock for all scenarios
    @MockBean
    public WorkloadService workloadService;
}