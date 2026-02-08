package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeCreateDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeProfileDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeUpdateDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerListItemDto;
import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import edu.epam.rd.autotasks.gymcrm.entity.User;
import edu.epam.rd.autotasks.gymcrm.enums.WorkloadUpdateType;
import edu.epam.rd.autotasks.gymcrm.repository.TraineeRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraineeService {
    private final UserService userService;
    private final TraineeRepository traineeRepository;
    private final TrainingRepository trainingRepository;
    private final WorkloadService workloadService;

    public record TraineeCreateResponse(String username, String password) {}

    @Transactional
    public TraineeCreateResponse createTrainee(TraineeCreateDto traineeCreateDto) {
        log.info("Creating new trainee: {} {}",
                traineeCreateDto.firstName(), traineeCreateDto.lastName());

        // preserve raw password to return to user (as requested in requirements)
        String rawPassword = userService.generateRawPassword();

        User newUser = new User(
                traineeCreateDto.firstName(),
                traineeCreateDto.lastName(),
                userService.generateUsername(traineeCreateDto.firstName(), traineeCreateDto.lastName()),
                userService.hashPassword(rawPassword)
        );

        Trainee trainee = new Trainee(
                newUser,
                traineeCreateDto.dateOfBirth(),
                traineeCreateDto.address()
        );

        Trainee savedTrainee = traineeRepository.save(trainee);

        log.info("Trainee successfully created: Username={}, ID={}",
                savedTrainee.getUser().getUsername(), savedTrainee.getUser().getUserId());

        return new TraineeCreateResponse(
                savedTrainee.getUser().getUsername(),
                rawPassword
        );
    }

    @Transactional(readOnly = true)
    public Optional<TraineeProfileDto> getTraineeProfile(String username) {
        log.info("Fetching trainee with Username={}", username);

        // query the trainer itself
        Trainee trainee = traineeRepository.findByUserUsername(username).orElse(null);

        if (trainee == null) return Optional.empty();

        // query associated trainees
        List<TrainerListItemDto> trainers = traineeRepository.findTraineeTrainers(username);


        TraineeProfileDto traineeProfileDto = new TraineeProfileDto(
                trainee.getUser().getFirstName(),
                trainee.getUser().getLastName(),
                trainee.getDateOfBirth(),
                trainee.getAddress(),
                trainee.getUser().isActive(),
                trainers
        );

        return Optional.of(traineeProfileDto);
    }

    @Transactional
    public Optional<TraineeProfileDto> updateTraineeProfile(String username, TraineeUpdateDto traineeUpdateDto) {
        log.info("Updating trainee with Username={}", username);

        // query the trainee itself
        Trainee trainee = traineeRepository.findByUserUsername(username).orElse(null);

        if (trainee == null) return Optional.empty();

        trainee.getUser().setFirstName(traineeUpdateDto.firstName());
        trainee.getUser().setLastName(traineeUpdateDto.lastName());

        if (traineeUpdateDto.dateOfBirth() != null)
            trainee.setDateOfBirth(traineeUpdateDto.dateOfBirth());
        if (traineeUpdateDto.address() != null)
            trainee.setAddress(traineeUpdateDto.address());

        Trainee updatedTrainee = traineeRepository.save(trainee);

        log.info("Trainee with Username={} successfully updated", username);

        return Optional.of(new TraineeProfileDto(
                updatedTrainee.getUser().getFirstName(),
                updatedTrainee.getUser().getLastName(),
                updatedTrainee.getDateOfBirth(),
                updatedTrainee.getAddress(),
                updatedTrainee.getUser().isActive(),
                traineeRepository.findTraineeTrainers(username)
        ));
    }



    @Transactional
    public void deleteTrainee(String username) {
        log.info("Attempting to delete trainee with Username={}", username);

        List<Training> trainings = trainingRepository.findAllByTraineeUserUsername(username);
        trainings.forEach(training -> workloadService.notifyWorkloadService(training, WorkloadUpdateType.DELETE));

        traineeRepository.deleteByUserUsername(username);

        log.info("Trainee with Username={} successfully deleted", username);
    }
}
