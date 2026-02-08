package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dto.training.TraineeTrainingListItemDto;
import edu.epam.rd.autotasks.gymcrm.dto.training.TrainerTrainingListItemDto;
import edu.epam.rd.autotasks.gymcrm.dto.training.TrainingCreateDto;
import edu.epam.rd.autotasks.gymcrm.entity.*;
import edu.epam.rd.autotasks.gymcrm.exception.UserNotFoundException;
import edu.epam.rd.autotasks.gymcrm.repository.TraineeRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainerRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingTypeRepository;
import edu.epam.rd.autotasks.gymcrm.service.WorkloadService;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TrainingServiceTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private WorkloadService workloadService;

    @InjectMocks
    private TrainingService trainingService;

    @BeforeAll
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @Order(1)
    void createTraining_ShouldCreateAndReturnTraining() {
        TrainingCreateDto dto = new TrainingCreateDto(
                "john.doe", "trainer.doe", "Strength Training",
                LocalDate.of(2025, 3, 10), Duration.ofMinutes(60)
        );

        User traineeUser = new User("John", "Doe", "john.doe", "password123");
        User trainerUser = new User("Trainer", "Doe", "trainer.doe", "password123");

        TrainingType specialization = new TrainingType("Strength");
        Trainee trainee = new Trainee(traineeUser, LocalDate.of(2000, 1, 15), "123 Main St");
        Trainer trainer = new Trainer(trainerUser, specialization);

        when(traineeRepository.findByUserUsername("john.doe")).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUserUsername("trainer.doe")).thenReturn(Optional.of(trainer));
        when(trainingRepository.save(any(Training.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Training createdTraining = trainingService.createTraining(dto);

        assertNotNull(createdTraining);
        assertEquals("Strength Training", createdTraining.getTrainingName());
        assertEquals(specialization, createdTraining.getTrainingType());
        assertEquals(LocalDate.of(2025, 3, 10), createdTraining.getTrainingDate());
        assertEquals(Duration.ofMinutes(60), createdTraining.getTrainingDuration());

        verify(trainingRepository, times(1)).save(any(Training.class));
    }

    @Test
    @Order(2)
    void createTraining_ShouldThrowException_WhenTraineeNotFound() {
        TrainingCreateDto dto = new TrainingCreateDto("john.doe", "trainer.doe", "Yoga", LocalDate.now(), Duration.ofMinutes(45));

        when(traineeRepository.findByUserUsername("john.doe")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> trainingService.createTraining(dto));
    }

    @Test
    @Order(3)
    void createTraining_ShouldThrowException_WhenTrainerNotFound() {
        TrainingCreateDto dto = new TrainingCreateDto("john.doe", "trainer.doe", "Yoga", LocalDate.now(), Duration.ofMinutes(45));

        when(traineeRepository.findByUserUsername("john.doe")).thenReturn(Optional.of(new Trainee()));
        when(trainerRepository.findByUserUsername("trainer.doe")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> trainingService.createTraining(dto));
    }

    @Test
    @Order(4)
    void getTraineeTrainings_ShouldReturnDtoList() {
        when(trainingRepository.findTraineeTrainings(anyString(), any(), any(), any(), any()))
                .thenReturn(List.of(new TraineeTrainingListItemDto(
                        "Workout A", LocalDate.now(), 1L, Duration.ofMinutes(30), "trainer1"
                )));

        List<TraineeTrainingListItemDto> trainings = trainingService.getTraineeTrainings(
                "john.doe", LocalDate.now(), LocalDate.now(), "trainer.doe", 1L);

        assertEquals(1, trainings.size());
        verify(trainingRepository, times(1)).findTraineeTrainings(anyString(), any(), any(), any(), any());
    }

    @Test
    @Order(5)
    void getTrainerTrainings_ShouldReturnDtoList() {
        when(trainingRepository.findTrainerTrainings(anyString(), any(), any(), any()))
                .thenReturn(List.of(new TrainerTrainingListItemDto(
                        "Workout B", LocalDate.now(), 1L, Duration.ofMinutes(45), "trainee1"
                )));

        List<TrainerTrainingListItemDto> trainings = trainingService.getTrainerTrainings(
                "trainer.doe", LocalDate.now(), LocalDate.now(), "john.doe");

        assertEquals(1, trainings.size());
        verify(trainingRepository, times(1)).findTrainerTrainings(anyString(), any(), any(), any());
    }
}
