package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dao.TrainingDao;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import edu.epam.rd.autotasks.gymcrm.entity.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TrainingServiceTest {

    @Mock
    private TrainingDao trainingDao;

    @InjectMocks
    private TrainingService trainingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateTraining() {
        Long traineeId = 1L;
        Long trainerId = 2L;
        String trainingName = "Strength Training";
        TrainingType trainingType = new TrainingType("Strength Training");
        LocalDate trainingDate = LocalDate.of(2025,3,10);
        Duration trainingDuration = Duration.ofHours(1);

        Training training = new Training(traineeId, trainerId, trainingName, trainingType, trainingDate, trainingDuration);
        when(trainingDao.saveTraining(any(Training.class))).thenReturn(training);

        Training createdTraining = trainingService.createTraining(traineeId, trainerId, trainingName, trainingType, trainingDate, trainingDuration);

        assertNotNull(createdTraining);
        assertEquals(trainingName, createdTraining.getTrainingName());
        assertEquals(trainingType, createdTraining.getTrainingTypeName());
        assertEquals(trainingDuration, createdTraining.getTrainingDuration());

        verify(trainingDao, times(1)).saveTraining(any(Training.class));
    }

    @Test
    void testGetTraining() {
        Long traineeId = 1L;
        Long trainerId = 2L;
        Training training = new Training(traineeId, trainerId, "Yoga", new TrainingType("Yoga"), LocalDate.of(2025,4,15), Duration.ofMinutes(45));
        when(trainingDao.getTraining(traineeId, trainerId)).thenReturn(Optional.of(training));

        Optional<Training> foundTraining = trainingService.getTraining(traineeId, trainerId);

        assertTrue(foundTraining.isPresent());
        assertEquals("Yoga", foundTraining.get().getTrainingName());

        verify(trainingDao, times(1)).getTraining(traineeId, trainerId);
    }

    @Test
    void testGetTraining_NotFound() {
        Long traineeId = 1L;
        Long trainerId = 2L;
        when(trainingDao.getTraining(traineeId, trainerId)).thenReturn(Optional.empty());

        Optional<Training> foundTraining = trainingService.getTraining(traineeId, trainerId);

        assertFalse(foundTraining.isPresent());

        verify(trainingDao, times(1)).getTraining(traineeId, trainerId);
    }
}
