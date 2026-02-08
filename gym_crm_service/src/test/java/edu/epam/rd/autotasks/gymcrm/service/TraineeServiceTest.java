package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeCreateDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeProfileDto;
import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
import edu.epam.rd.autotasks.gymcrm.entity.User;
import edu.epam.rd.autotasks.gymcrm.repository.TraineeRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingRepository;
import edu.epam.rd.autotasks.gymcrm.service.WorkloadService;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TraineeServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private WorkloadService workloadService;

    @InjectMocks
    private TraineeService traineeService;

    @BeforeAll
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void resetMocks() {
        org.mockito.Mockito.reset(userService, traineeRepository, trainingRepository, workloadService);
    }

    @Test
    @Order(1)
    void testCreateTrainee() {
        TraineeCreateDto traineeCreateDto = new TraineeCreateDto("John", "Doe", LocalDate.parse("2000-01-15"), "123 Main St");
        User user = new User("John", "Doe", "John.Doe", "randomPass123");
        Trainee trainee = new Trainee(user, LocalDate.parse("2000-01-15"), "123 Main St");

        when(userService.generateUsername("John", "Doe")).thenReturn("John.Doe");
        when(userService.generateRawPassword()).thenReturn("randomPass123");
        when(userService.hashPassword("randomPass123")).thenReturn("randomHash123");
        when(traineeRepository.save(any(Trainee.class))).thenReturn(trainee);

        TraineeService.TraineeCreateResponse credentials = traineeService.createTrainee(traineeCreateDto);

        assertNotNull(credentials);
        assertEquals("John.Doe", credentials.username());
        assertEquals("randomPass123", credentials.password());

        verify(traineeRepository, times(1)).save(any(Trainee.class));
    }

    @Test
    @Order(2)
    void testGetTraineeByUsername() {
        String username = "Alice.Smith";
        User user = new User("Alice", "Smith", username, "securePass");
        Trainee trainee = new Trainee(user, LocalDate.parse("1995-05-20"), "456 Elm St");

        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(trainee));
        when(traineeRepository.findTraineeTrainers(username)).thenReturn(List.of());

        Optional<TraineeProfileDto> foundTrainee = traineeService.getTraineeProfile(username);

        assertTrue(foundTrainee.isPresent());
        assertEquals("Alice", foundTrainee.get().firstName());
        assertEquals("Smith", foundTrainee.get().lastName());
        assertEquals("456 Elm St", foundTrainee.get().address());

        verify(traineeRepository, times(1)).findByUserUsername(username);
    }

    @Test
    @Order(3)
    void testGetTraineeByUsername_NotFound() {
        String username = "unknown.user";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        Optional<TraineeProfileDto> foundTrainee = traineeService.getTraineeProfile(username);

        assertFalse(foundTrainee.isPresent());
        verify(traineeRepository, times(1)).findByUserUsername(username);
    }

    @Test
    @Order(4)
    void testDeleteTrainee() {
        String username = "John.Doe";

        when(trainingRepository.findAllByTraineeUserUsername(username)).thenReturn(List.of());
        doNothing().when(traineeRepository).deleteByUserUsername(username);

        traineeService.deleteTrainee(username);

        verify(trainingRepository, times(1)).findAllByTraineeUserUsername(username);
        verify(traineeRepository, times(1)).deleteByUserUsername(username);
    }
}
