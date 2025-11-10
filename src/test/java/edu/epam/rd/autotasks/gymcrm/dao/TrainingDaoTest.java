package edu.epam.rd.autotasks.gymcrm.dao;

import edu.epam.rd.autotasks.gymcrm.dao.TrainingDao;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import edu.epam.rd.autotasks.gymcrm.entity.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TrainingDaoTest {
    private TrainingDao trainingDao;

    @BeforeEach
    public void setUp() {
        // Manually injecting a ConcurrentHashMap to the TrainingDao
        this.trainingDao = new TrainingDao();
        this.trainingDao.setTrainingStorage(new ConcurrentHashMap<>());
    }

    // Helper method to create a Training object
    private Training createDummyTraining() {
        return new Training(
                1L,
                2L,
                "Cardio",
                new TrainingType("Cardio"),
                LocalDate.of(2021,8,1),
                Duration.ofMinutes(30)
        );
    }

    @Test
    public void testSaveTraining() {
        Training training = this.createDummyTraining();
        trainingDao.saveTraining(training);

        Optional<Training> retrievedTraining = trainingDao.getTraining(1L, 2L);

        assertTrue(retrievedTraining.isPresent());
        assertEquals(training, retrievedTraining.get());
    }

    @Test
    public void getTraining_WhenTrainingDoesNotExist_ReturnsEmptyOptional() {
        Optional<Training> retrievedTraining = trainingDao.getTraining(1L, 2L);

        assertTrue(retrievedTraining.isEmpty());
    }

    @Test
    public void getTraining_WhenTrainingExists_ReturnsTraining() {
        Training training = this.createDummyTraining();
        trainingDao.saveTraining(training);

        Optional<Training> retrievedTraining = trainingDao.getTraining(1L, 2L);

        assertTrue(retrievedTraining.isPresent());
        assertEquals(training, retrievedTraining.get());
    }
}
