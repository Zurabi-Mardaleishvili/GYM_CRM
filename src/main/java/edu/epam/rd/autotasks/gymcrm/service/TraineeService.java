package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dao.TraineeDao;
import edu.epam.rd.autotasks.gymcrm.dao.TrainerDao;
import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Service
public class TraineeService {
    private UserService userService;
    @Autowired
    private TraineeDao traineeDao;

    // Setter injections (according to task requirements)
    @Autowired
    public void setUserService(UserService userService) {
            this.userService = userService;
    }


    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        log.info("Creating new trainee: {} {}, Date of Birth={}, Address={}", firstName, lastName, dateOfBirth, address);
        String username = generateUsername(firstName, lastName);
        String password = userService.generatePassword();
        long userId = userService.generateUserId();
        long traineeId = userService.generateTraineeId();
        Trainee trainee = new Trainee(
                userId,
                firstName,
                lastName,
                username,
                password,
                dateOfBirth,
                address
        );
        // Assign distinct primary traineeId separate from userId (userId acts as FK)
        trainee.setTraineeId(traineeId);

        Trainee savedTrainee = traineeDao.saveTrainee(trainee);

        log.info("Trainee successfully created: ID={}, Username={}, Address={}",
                savedTrainee.getUserId(), savedTrainee.getUsername(), savedTrainee.getAddress());

        return savedTrainee;
    }

    public Optional<Trainee> getTrainee(Long userId) {
        log.info("Fetching trainee with ID={}", userId);

        Optional<Trainee> trainee = traineeDao.getTrainee(userId);

        if (trainee.isPresent()) {
            log.info("Trainee found: ID={}, Username={}, Address={}",
                    trainee.get().getUserId(), trainee.get().getUsername(), trainee.get().getAddress());
        } else {
            log.warn("No trainee found with ID={}", userId);
        }

        return trainee;
    }

    public boolean deleteTrainee(Long userId) {
        log.info("Deleting trainee with ID={}", userId);

        boolean deleted = traineeDao.deleteTrainee(userId);

        if (deleted) {
            log.info("Trainee successfully deleted: ID={}", userId);
        } else {
            log.warn("Failed to delete trainee: ID {} does not exist", userId);
        }
        
        return deleted;
    }

    public Trainee updateTrainee(Trainee trainee) {
        log.info("Updating trainee: ID={}, Username={}, New Address={}",
                trainee.getUserId(), trainee.getUsername(), trainee.getAddress());

        Trainee updatedTrainee = traineeDao.updateTrainee(trainee);

        log.info("Trainee successfully updated: ID={}, New Address={}",
                updatedTrainee.getUserId(), updatedTrainee.getAddress());

        return updatedTrainee;
    }

    // Move username uniqueness logic into service level using DAOs
    private boolean isUsernameTaken(String username) {
        return traineeDao.existsByUsername(username);
    }

    private String generateUsername(String firstName, String lastName) {
        String base = firstName + "." + lastName;
        String username = base;
        int counter = 1;
        while (isUsernameTaken(username)) {
            username = base + counter;
            counter++;
        }
        log.info("Generated unique username for trainee: {}", username);
        return username;
    }
}
