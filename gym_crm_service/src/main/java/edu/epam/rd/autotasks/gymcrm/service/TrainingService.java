package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dto.training.TraineeTrainingListItemDto;
import edu.epam.rd.autotasks.gymcrm.dto.training.TrainerTrainingListItemDto;
import edu.epam.rd.autotasks.gymcrm.dto.training.TrainingCreateDto;
import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import edu.epam.rd.autotasks.gymcrm.enums.WorkloadUpdateType;
import edu.epam.rd.autotasks.gymcrm.exception.ApiException;
import edu.epam.rd.autotasks.gymcrm.exception.UserNotFoundException;
import edu.epam.rd.autotasks.gymcrm.repository.TraineeRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainerRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingService {
    private final TrainerRepository trainerRepository;
    private final TraineeRepository traineeRepository;
    private final TrainingRepository trainingRepository;
    private final WorkloadService workloadService;

    @Transactional
    public Training createTraining(TrainingCreateDto trainingCreateDto) {

        if (trainingCreateDto.trainingDuration().isNegative()) {
            throw new ApiException("VALIDATION_ERROR", "Training duration must be positive", HttpStatus.BAD_REQUEST);
        }

        Trainee trainee = traineeRepository.findByUserUsername(trainingCreateDto.traineeUsername())
                .orElseThrow(UserNotFoundException::new);

        Trainer trainer = trainerRepository.findByUserUsername(trainingCreateDto.trainerUsername())
                .orElseThrow(UserNotFoundException::new);

        Training training = new Training(
                trainee,
                trainer,
                trainer.getSpecialization(), // Infer training type from trainer specialization
                trainingCreateDto.trainingName(),
                trainingCreateDto.trainingDate(),
                trainingCreateDto.trainingDuration()
        );

        Training savedTraining = trainingRepository.save(training);

        try {
            workloadService.notifyWorkloadService(savedTraining, WorkloadUpdateType.ADD);
        } catch (Exception e) {
            log.warn("Failed to notify workload service for training ID={}, " +
                    "will rely on fallback: {}", savedTraining.getId(), e.getMessage());
        }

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

    @Transactional(readOnly = true)
    public List<TraineeTrainingListItemDto> getTraineeTrainings(String traineeUsername, LocalDate fromDate, LocalDate toDate, String trainerName, Long trainingTypeId) {
        return trainingRepository.findTraineeTrainings(traineeUsername, fromDate, toDate, trainerName, trainingTypeId);
    }

    @Transactional(readOnly = true)
    public List<TrainerTrainingListItemDto> getTrainerTrainings(String trainerUsername, LocalDate fromDate, LocalDate toDate, String traineeName) {
        return trainingRepository.findTrainerTrainings(trainerUsername, fromDate, toDate, traineeName);
    }

    // In TrainingService.java
    @Transactional
    public void deleteTraining(Long id) {
        Training training = trainingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Training not found with id: " + id));

        workloadService.notifyWorkloadService(training, WorkloadUpdateType.DELETE);
        trainingRepository.delete(training);
        log.info("Training deleted: ID={}", id);
    }

}
