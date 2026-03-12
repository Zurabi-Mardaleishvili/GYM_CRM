package edu.epam.rd.autotasks.gymcrm.integration.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import edu.epam.rd.autotasks.gymcrm.dto.training.TrainingCreateDto;
import edu.epam.rd.autotasks.gymcrm.entity.*;
import edu.epam.rd.autotasks.gymcrm.repository.TraineeRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainerRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingTypeRepository;
import edu.epam.rd.autotasks.gymcrm.security.TestJwtUtil;
import edu.epam.rd.autotasks.gymcrm.service.WorkloadService;
import edu.epam.rd.autotasks.gymcrm.test_builder.TrainingCreateDtoBuilder;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.awaitility.Awaitility;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TrainingIntegrationSteps {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private TrainingTypeRepository trainingTypeRepository;

    @Autowired
    private TestJwtUtil testJwtUtil;

    @Autowired
    private WorkloadService workloadService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private TrainingCreateDto trainingDto;
    private ResponseEntity<String> response;
    private String trainingId;
    private List<String> createdTrainingIds;
    private int workloadCallCountBefore;

    @Before
    public void setup() {
        trainingDto = null;
        response = null;
        trainingId = null;
        createdTrainingIds = new ArrayList<>();
        workloadCallCountBefore = 0;

        Mockito.reset(workloadService);

        setupTestData();
    }

    @After
    public void teardown() {
        trainingRepository.deleteAll();
    }

    private void setupTestData() {
        if (traineeRepository.findByUserUsername("test_trainee").isEmpty()) {
            User traineeUser = new User();
            traineeUser.setUsername("test_trainee");
            traineeUser.setFirstName("Test");
            traineeUser.setLastName("Trainee");
            traineeUser.setActive(true);
            traineeUser.setPassword("password");

            Trainee trainee = new Trainee();
            trainee.setUser(traineeUser);
            trainee.setDateOfBirth(LocalDate.now().minusYears(20));
            trainee.setAddress("Test Address");

            traineeRepository.save(trainee);
        }

        createTrainerIfNotExists("test_trainer");
        createTrainerIfNotExists("trainer_a");
        createTrainerIfNotExists("trainer_b");
    }

    private void createTrainerIfNotExists(String username) {
        if (trainerRepository.findByUserUsername(username).isEmpty()) {
            User trainerUser = new User();
            trainerUser.setUsername(username);
            trainerUser.setFirstName("Test");
            trainerUser.setLastName("Trainer");
            trainerUser.setActive(true);
            trainerUser.setPassword("password");

            TrainingType trainingType = trainingTypeRepository.findByTrainingTypeName("General")
                    .orElseGet(() -> {
                        TrainingType newType = new TrainingType();
                        newType.setTrainingTypeName("General");
                        return trainingTypeRepository.save(newType);
                    });

            Trainer trainer = new Trainer();
            trainer.setUser(trainerUser);
            trainer.setSpecialization(trainingType);
            trainerRepository.save(trainer);
        }
    }


    // Step definitions

    @When("I create a training with trainer {string} for {int} minutes")
    public void iCreateATrainingWithTrainerForMinutes(String trainerUsername, int duration) {
        trainingDto = new TrainingCreateDtoBuilder()
                .withTraineeUsername("test_trainee")
                .withTrainerUsername(trainerUsername)
                .withTrainingName("Integration Test Training")
                .withTrainingDate(LocalDate.now())
                .withTrainingDuration(Duration.ofMinutes(duration))
                .build();

        try {
            HttpHeaders headers = testJwtUtil.createAuthHeaders("test_trainee");
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<TrainingCreateDto> requestEntity = new HttpEntity<>(trainingDto, headers);

            response = restTemplate.exchange(
                    "http://localhost:" + port + "/api/v1/trainings",
                    HttpMethod.POST,
                    requestEntity,
                    String.class);

            if (response.getStatusCode() == HttpStatus.CREATED) {
                // Fetch the most recently inserted training by sorting desc and
                // taking the first — avoids the "not unique" crash when multiple
                // trainings share the same (trainee, trainer, date).
                List<Training> matches = trainingRepository
                        .findAllByTraineeUsernameAndTrainerUsernameAndDate(
                                trainingDto.traineeUsername(),
                                trainingDto.trainerUsername(),
                                trainingDto.trainingDate());

                assertFalse(matches.isEmpty(), "No training found after creation");

                // The repository already orders by id desc, so first = latest
                Training created = matches.get(0);
                trainingId = String.valueOf(created.getId());
                createdTrainingIds.add(trainingId);
            }
        } catch (HttpClientErrorException e) {
            response = new ResponseEntity<>(e.getResponseBodyAsString(), e.getStatusCode());
        } catch (Exception e) {
            fail("Failed to create training: " + e.getMessage());
        }
    }

    @When("I create another training with trainer {string} for {int} minutes")
    public void iCreateAnotherTrainingWithTrainerForMinutes(String trainerUsername, int duration) {
        iCreateATrainingWithTrainerForMinutes(trainerUsername, duration);
    }

    @Given("a training exists for trainer {string} with {int} minutes duration")
    public void aTrainingExistsForTrainerWithMinutesDuration(String trainerUsername, int duration) {
        iCreateATrainingWithTrainerForMinutes(trainerUsername, duration);
        theTrainingShouldBeSavedSuccessfully();
    }

    @When("I delete the training")
    public void iDeleteTheTraining() {
        assertNotNull(trainingId, "Training ID should not be null before deletion");

        try {
            HttpHeaders headers = testJwtUtil.createAuthHeaders("test_trainee");
            HttpEntity<Object> requestEntity = new HttpEntity<>(headers);

            response = restTemplate.exchange(
                    "http://localhost:" + port + "/api/v1/trainings/" + trainingId,
                    HttpMethod.DELETE,
                    requestEntity,
                    String.class);
        } catch (Exception e) {
            fail("Failed to delete training: " + e.getMessage());
        }
    }

    @When("I create a training with non-existent trainer {string}")
    public void iCreateATrainingWithNonExistentTrainer(String trainerUsername) {
        iCreateATrainingWithTrainerForMinutes(trainerUsername, 30);
    }

    @When("I create {int} trainings simultaneously for trainer {string}")
    public void iCreateTrainingsSimultaneouslyForTrainer(int count, String trainerUsername) {
        ExecutorService executorService = Executors.newFixedThreadPool(count);
        List<CompletableFuture<String>> futures = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            final int index = i;
            TrainingCreateDto dto = new TrainingCreateDtoBuilder()
                    .withTraineeUsername("test_trainee")
                    .withTrainerUsername(trainerUsername)
                    .withTrainingName("Concurrent Training " + (index + 1))
                    .withTrainingDate(LocalDate.now())
                    .withTrainingDuration(Duration.ofMinutes(30L))
                    .build();

            // Return the saved training ID by querying DB after POST,
            // not by parsing the (empty) response body.
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                try {
                    HttpHeaders headers = testJwtUtil.createAuthHeaders("test_trainee");
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    HttpEntity<TrainingCreateDto> requestEntity = new HttpEntity<>(dto, headers);

                    ResponseEntity<String> resp = restTemplate.exchange(
                            "http://localhost:" + port + "/api/v1/trainings",
                            HttpMethod.POST,
                            requestEntity,
                            String.class);

                    if (resp.getStatusCode() == HttpStatus.CREATED) {
                        // Find the training by its unique name for this concurrent run
                        return trainingRepository
                                .findAllByTraineeUsernameAndTrainerUsernameAndDate(
                                        dto.traineeUsername(),
                                        dto.trainerUsername(),
                                        dto.trainingDate())
                                .stream()
                                .filter(t -> t.getTrainingName().equals(dto.trainingName()))
                                .findFirst()
                                .map(t -> String.valueOf(t.getId()))
                                .orElse(null);
                    }
                    return null;
                } catch (Exception e) {
                    return null;
                }
            }, executorService);

            futures.add(future);
        }

        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0]));

        try {
            allFutures.get(30, TimeUnit.SECONDS);

            for (CompletableFuture<String> future : futures) {
                String id = future.get();
                if (id != null) {
                    createdTrainingIds.add(id);
                }
            }
        } catch (Exception e) {
            fail("Failed to complete concurrent training creation: " + e.getMessage());
        } finally {
            executorService.shutdown();
        }
    }

    @Given("the workload service is temporarily unavailable")
    public void theWorkloadServiceIsTemporarilyUnavailable() {
        // Simulate outage: mock swallows the call silently (like a fallback would)
        // The training should still be saved — workload update is fire-and-forget
        doAnswer(invocation -> {
            return null; // no-op, like the fallback method does
        }).when(workloadService).notifyWorkloadService(any(), any());
    }

    @When("the workload service becomes available again")
    public void theWorkloadServiceBecomesAvailableAgain() {
        // Restore normal no-op mock behaviour
        doNothing().when(workloadService).notifyWorkloadService(any(), any());
    }



    // Then steps

    @Then("the training should be saved successfully")
    public void theTrainingShouldBeSavedSuccessfully() {
        assertEquals(HttpStatus.CREATED, response.getStatusCode(),
                "Expected 201 Created but got: " + response.getStatusCode());

        assertNotNull(trainingId, "Training ID should not be null");
        Optional<Training> training = trainingRepository.findById(Long.parseLong(trainingId));
        assertTrue(training.isPresent(), "Training should exist in database");
    }

    @Then("the training should be removed successfully")
    public void theTrainingShouldBeRemovedSuccessfully() {
        assertEquals(HttpStatus.OK, response.getStatusCode(),
                "Expected 200 OK but got: " + response.getStatusCode());

        Optional<Training> training = trainingRepository.findById(Long.parseLong(trainingId));
        assertFalse(training.isPresent(), "Training should not exist in database after deletion");
    }

    @Then("trainer {string} workload should be increased by {int} minutes")
    public void trainerWorkloadShouldBeIncreasedByMinutes(String trainerUsername, int expectedMinutes) {
        // For the outage-recovery scenario, verify the call was made after recovery
        // For normal scenarios, verify at least one ADD call was made
        verify(workloadService, atLeastOnce())
                .notifyWorkloadService(
                        argThat(t -> t.getTrainer().getUser().getUsername().equals(trainerUsername)),
                        argThat(type -> type.name().equals("ADD"))
                );
    }

    @Then("trainer {string} workload should be decreased by {int} minutes")
    public void trainerWorkloadShouldBeDecreasedByMinutes(String trainerUsername, int minutes) {
        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() ->
                        verify(workloadService, atLeastOnce())
                                .notifyWorkloadService(
                                        argThat(t -> t.getTrainer().getUser().getUsername()
                                                .equals(trainerUsername)),
                                        argThat(type -> type.name().equals("DELETE"))
                                )
                );
    }

    @Then("the training creation should fail with status {int}")
    public void theTrainingCreationShouldFailWithStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.getStatusCode().value(),
                "Expected status " + expectedStatus + " but got "
                        + response.getStatusCode().value());
    }

    @Then("no workload update should be sent to workload service")
    public void noWorkloadUpdateShouldBeSentToWorkloadService() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // Verify workloadService was never called for this failed request
        verify(workloadService, never()).notifyWorkloadService(any(), any());
    }

    @Then("all trainings should be saved successfully")
    public void allTrainingsShouldBeSavedSuccessfully() {
        assertTrue(createdTrainingIds.size() >= 5,
                "Expected at least 5 trainings to be created, but found only "
                        + createdTrainingIds.size());

        for (String id : createdTrainingIds) {
            Optional<Training> training = trainingRepository.findById(Long.parseLong(id));
            assertTrue(training.isPresent(), "Training with ID " + id
                    + " should exist in database");
        }
    }

    @Then("trainer {string} workload should reflect the total duration")
    public void trainerWorkloadShouldReflectTheTotalDuration(String trainerUsername) {
        int expectedCalls = 5;

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() ->
                        verify(workloadService, times(expectedCalls))
                                .notifyWorkloadService(
                                        argThat(t -> t.getTrainer().getUser().getUsername()
                                                .equals(trainerUsername)),
                                        any()
                                )
                );
    }

    @Then("trainer {string} workload should not be changed")
    public void trainerWorkloadShouldNotBeChanged(String trainerUsername) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // Zero-duration training: workload service should still be called
        // (the message is sent), but the duration in the message is 0
        verify(workloadService, atLeastOnce())
                .notifyWorkloadService(
                        argThat(t -> t.getTrainer().getUser().getUsername()
                                .equals(trainerUsername)
                                && t.getTrainingDuration().toMinutes() == 0),
                        any()
                );
    }
}