package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeListItemDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerCreateDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerListItemDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerProfileDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerUpdateDto;
import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import edu.epam.rd.autotasks.gymcrm.entity.TrainingType;
import edu.epam.rd.autotasks.gymcrm.entity.User;
import edu.epam.rd.autotasks.gymcrm.repository.TrainerRepository;
import edu.epam.rd.autotasks.gymcrm.repository.TrainingTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerService {
    private final UserService userService;
    private final TrainerRepository trainerRepository;
    private final TrainingTypeRepository trainingTypeRepository;

    public Map<String, String> createTrainer(TrainerCreateDto trainerCreateDto) {
        log.info("Creating new trainer: {} {}, Specialization={}",
                trainerCreateDto.getFirstName(), trainerCreateDto.getLastName(), trainerCreateDto.getSpecializationId());

        // preserve raw password to return to user (as requested in requirements)
        String rawPassword = userService.generateRawPassword();

        User newUser = new User(
                trainerCreateDto.getFirstName(),
                trainerCreateDto.getLastName(),
                userService.generateUsername(trainerCreateDto.getFirstName(), trainerCreateDto.getLastName()),
                userService.hashPassword(rawPassword)
        );

        System.out.println(trainingTypeRepository.findAll());
        TrainingType trainingType = trainingTypeRepository
                .findById(trainerCreateDto.getSpecializationId())
                .orElseThrow(NoSuchElementException::new);

        Trainer trainer = new Trainer(newUser, trainingType);

        Trainer savedTrainer = trainerRepository.save(trainer);

        log.info("Trainer successfully created: ID={}, Username={}, Specialization={}",
                savedTrainer.getUser().getUserId(), savedTrainer.getUser().getUsername(), savedTrainer.getSpecialization());

        return Map.of(
                "username", savedTrainer.getUser().getUsername(),
                "password", rawPassword
        );
    }

    public Optional<TrainerProfileDto> getTrainerProfile(String username) {
        log.info("Fetching trainer with Username={}", username);

        // query the trainer itself
        Trainer trainer = trainerRepository.findByUserUsername(username).orElse(null);

        if (trainer == null) return Optional.empty();

        // query associated trainees
        List<TraineeListItemDto> trainees = trainerRepository.findTrainerTrainees(username);


        TrainerProfileDto trainerProfileDto = new TrainerProfileDto(
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getSpecialization().getTrainingTypeId(),
                trainer.getUser().isActive(),
                trainees
        );

        return Optional.of(trainerProfileDto);
    }

    public Optional<TrainerProfileDto> updateTrainerProfile(TrainerUpdateDto trainerUpdateDto) {
        log.info("Updating trainer with Username={}", trainerUpdateDto.getUsername());

        // query the trainer itself
        Trainer trainer = trainerRepository.findByUserUsername(trainerUpdateDto.getUsername()).orElse(null);

        if (trainer == null) return Optional.empty();

        trainer.getUser().setUsername(trainerUpdateDto.getUsername());
        trainer.getUser().setFirstName(trainerUpdateDto.getFirstName());
        trainer.getUser().setLastName(trainerUpdateDto.getLastName());

        Trainer updatedTrainer = trainerRepository.save(trainer);

        log.info("Trainer successfully updated: ID={}, Username={}",
                updatedTrainer.getUser().getUserId(), updatedTrainer.getUser().getUsername());

        return Optional.of(new TrainerProfileDto(
                updatedTrainer.getUser().getFirstName(),
                updatedTrainer.getUser().getLastName(),
                updatedTrainer.getSpecialization().getTrainingTypeId(),
                updatedTrainer.getUser().isActive(),
                trainerRepository.findTrainerTrainees(trainerUpdateDto.getUsername())
        ));
    }

    public List<TrainerListItemDto> getUnassignedTrainers(String username) {
        return trainerRepository.findTrainersNotAssignedToTrainee(username);
    }
}
