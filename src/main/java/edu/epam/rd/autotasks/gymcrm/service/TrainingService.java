package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dto.training.TrainingCreateDto;
import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import edu.epam.rd.autotasks.gymcrm.entity.TrainingType;
import edu.epam.rd.autotasks.gymcrm.repository.TraineeRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainerRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingService {
    private final TrainerRepository trainerRepository;
    private final TraineeRepository traineeRepository;
    private final TrainingTypeRepository trainingTypeRepository;
    private final TrainingRepository trainingRepository;

    public Training createTraining(TrainingCreateDto trainingCreateDto) {

        Trainee trainee = traineeRepository.findById(trainingCreateDto.getTraineeId())
                .orElseThrow(() -> new IllegalArgumentException("Trainee not found: " + trainingCreateDto.getTraineeId()));

        Trainer trainer = trainerRepository.findById(trainingCreateDto.getTrainerId())
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found: " + trainingCreateDto.getTrainerId()));

        TrainingType trainingType = trainingTypeRepository.findByTrainingTypeName(trainingCreateDto.getTrainingTypeName())
                .orElseThrow(() -> new NoSuchElementException("Training Type not found: " + trainingCreateDto.getTrainingTypeName()));

        Training training = new Training(
                trainee,
                trainer,
                trainingType,
                trainingCreateDto.getTrainingName(),
                trainingCreateDto.getTrainingDate(),
                trainingCreateDto.getTrainingDuration()
        );

        Training savedTraining = trainingRepository.save(training);

        // Log Success
        log.info("Training successfully created: ID={}, Trainee={}, Trainer={}, Training Type={}, Training Name={}, Training Date={}, Training Duration={}",
                savedTraining.getId(),
                savedTraining.getTrainee().getUser().getUsername(),
                savedTraining.getTrainer().getUser().getUsername(),
                savedTraining.getTrainingType().getTrainingTypeName(),
                savedTraining.getTrainingName(),
                savedTraining.getTrainingDate(),
                savedTraining.getTrainingDuration());

        return savedTraining;
    }

    public List<Training> getTraineeTrainings(String traineeUsername, LocalDate fromDate, LocalDate toDate, String trainerName, String trainingType) {
        return trainingRepository.findTraineeTrainings(traineeUsername, fromDate, toDate, trainerName, trainingType);
    }

    public List<Training> getTrainerTrainings(String trainerUsername, LocalDate fromDate, LocalDate toDate, String traineeName) {
        return trainingRepository.findTrainerTrainings(trainerUsername, fromDate, toDate, traineeName);
    }
}
