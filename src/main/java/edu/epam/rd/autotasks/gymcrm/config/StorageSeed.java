package edu.epam.rd.autotasks.gymcrm.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import edu.epam.rd.autotasks.gymcrm.entity.TrainingType;
import edu.epam.rd.autotasks.gymcrm.service.TraineeService;
import edu.epam.rd.autotasks.gymcrm.service.TrainerService;
import edu.epam.rd.autotasks.gymcrm.service.TrainingService;
import jakarta.annotation.PostConstruct;

import java.time.Duration;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Component
public class StorageSeed {
    private static final Logger logger = Logger.getLogger(StorageSeed.class.getName());

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Value("${seed.file.path}")
    private String seedFilePath;

    @Autowired
    public StorageSeed(TraineeService traineeService, TrainerService trainerService, TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    @PostConstruct
    public void seedDatabase() {
        logger.info("Seeding database from file: " + seedFilePath);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            SeedData seedData = objectMapper.readValue(new File(seedFilePath), SeedData.class);

            // Load trainees
            for (Trainee trainee : seedData.getTrainees()) {
                Trainee createdTrainee = traineeService.createTrainee(
                        trainee.getUser().getFirstName(),
                        trainee.getUser().getLastName(),
                        trainee.getDateOfBirth(),
                        trainee.getAddress()
                );
                logger.info("Seeded Trainee: " + createdTrainee.getUser().getUsername());
            }

            // Load trainers
            for (Trainer trainer : seedData.getTrainers()) {
                Trainer createdTrainer = trainerService.createTrainer(
                        trainer.getUser().getFirstName(),
                        trainer.getUser().getLastName(),
                        trainer.getSpecialization()
                );
                logger.info("Seeded Trainer: " + createdTrainer.getUser().getUsername());
            }

            // Load trainings
            for (TrainingData training : seedData.getTrainings()) {
                TrainingType trainingType = new TrainingType(training.getTrainingType());
                Training createdTraining = trainingService.createTraining(
                        training.getTraineeId(),
                        training.getTrainerId(),
                        training.getTrainingName(),
                        trainingType,
                        training.getTrainingDate(),
                        Duration.ofMinutes(training.getTrainingDurationMinutes())
                );
                logger.info("Seeded Training: " + createdTraining.getTrainingTypeName().getTrainingTypeName());
            }

            logger.info("Seeding completed successfully!");
        } catch (IOException e) {
            logger.severe("Error reading seeding file: " + e.getMessage());
        }
    }

    // Internal class for JSON parsing
    private static class SeedData {
        private List<Trainee> trainees;
        private List<Trainer> trainers;
        private List<TrainingData> trainings;

        public List<Trainee> getTrainees() {
            return trainees;
        }

        public List<Trainer> getTrainers() {
            return trainers;
        }

        public List<TrainingData> getTrainings() {
            return trainings;
        }
    }


    private static class TrainingData {
        private Long traineeId;
        private Long trainerId;
        private String trainingName;
        private String trainingType;
        private String trainingDate;
        private int trainingDurationMinutes;

        public Long getTraineeId() {
            return traineeId;
        }

        public Long getTrainerId() {
            return trainerId;
        }

        public String getTrainingName() {
            return trainingName;
        }

        public String getTrainingType() {
            return trainingType;
        }

        public String getTrainingDate() {
            return trainingDate;
        }

        public int getTrainingDurationMinutes() {
            return trainingDurationMinutes;
        }
    }
}
