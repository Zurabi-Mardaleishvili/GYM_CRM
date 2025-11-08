package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dao.TraineeDao;
import edu.epam.rd.autotasks.gymcrm.dao.TrainerDao;
import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class TrainerService {
    private UserService userService;
    @Autowired
    private TrainerDao trainerDao;

    //setter injections
    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Trainer createTrainer(String firstName, String lastName, String specialization) {
        log.info("Creating new trainer: {} {}, Specialization={}", firstName, lastName, specialization);
        String username = generateUsername(firstName, lastName);
        String password = userService.generatePassword();
        long userId = userService.generateUserId();
        long trainerId = userService.generateTrainerId();
        Trainer trainer = new Trainer(
                userId,
                firstName,
                lastName,
                username,
                password,
                specialization
        );
        // Assign distinct primary trainerId separate from userId (userId acts as FK)
        trainer.setTrainerId(trainerId);

        Trainer savedTrainer = trainerDao.saveTrainer(trainer);

        log.info("Trainer successfully created: ID={}, Username={}, Specialization={}",
                savedTrainer.getUserId(), savedTrainer.getUsername(), savedTrainer.getSpecialization());

        return savedTrainer;
    }

    public Optional<Trainer> getTrainer(Long userId) {
        log.info("Fetching trainer with ID={}", userId);

        Optional<Trainer> trainer = trainerDao.getTrainer(userId);

        if (trainer.isPresent()) {
            log.info("Trainer found: ID={}, Username={}, Specialization={}",
                    trainer.get().getUserId(), trainer.get().getUsername(), trainer.get().getSpecialization());
        } else {
            log.warn("No trainer found with ID={}", userId);
        }

        return trainer;
    }

    public Trainer updateTrainer(Trainer trainer) {
        log.info("Updating trainer: ID={}, Username={}, Specialization={}",
                trainer.getUserId(), trainer.getUsername(), trainer.getSpecialization());

        Trainer updatedTrainer = trainerDao.updateTrainer(trainer);

        log.info("Trainer successfully updated: ID={}, New Specialization={}",
                updatedTrainer.getUserId(), updatedTrainer.getSpecialization());

        return updatedTrainer;
    }

    // Move username uniqueness logic into service level using DAOs
    private boolean isUsernameTaken(String username) {
        return trainerDao.existsByUsername(username);
    }

    private String generateUsername(String firstName, String lastName) {
        String base = firstName + "." + lastName;
        String username = base;
        int counter = 1;
        while (isUsernameTaken(username)) {
            username = base + counter;
            counter++;
        }
        log.info("Generated unique username for trainer: {}", username);
        return username;
    }
}
