package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeCreateDto;
import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
import edu.epam.rd.autotasks.gymcrm.entity.User;
import edu.epam.rd.autotasks.gymcrm.repository.TraineeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.NoSuchElementException;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraineeService {
    private final UserService userService;
    private final TraineeRepository traineeRepository;

    public Trainee createTrainee(TraineeCreateDto traineeCreateDto) {
        log.info("Creating new trainee: {} {}, Date of Birth={}, Address={}",
                traineeCreateDto.getFirstName(), traineeCreateDto.getLastName(), traineeCreateDto.getDateOfBirth(), traineeCreateDto.getAddress());

        User newUser = new User(
                traineeCreateDto.getFirstName(),
                traineeCreateDto.getLastName(),
                userService.generateUsername(traineeCreateDto.getFirstName(), traineeCreateDto.getLastName()),
                userService.generatePassword()
        );

        Trainee trainee = new Trainee(
                newUser,
                traineeCreateDto.getDateOfBirth(),
                traineeCreateDto.getAddress()
        );
        Trainee savedTrainee = traineeRepository.save(trainee);

        log.info("Trainee successfully created: Username={}, ID={}, Address={}",
                savedTrainee.getUser().getUsername(), savedTrainee.getUser().getUserId(), savedTrainee.getAddress());

        return savedTrainee;
    }

    public Optional<Trainee> getTraineeByUsername(String username) {
        log.info("Fetching trainee with Username={}", username);

        Optional<Trainee> trainee = traineeRepository.findByUsername(username);

        if (trainee.isPresent())
            log.info("Trainee found: ID={}", trainee.get().getTraineeId());
        else
            log.warn("No trainee found with Username={}", username);

        return trainee;
    }

    public Trainee updateTraineeProfile(TraineeUpdateDto traineeUpdateDto, String username) {
        log.info("Updating trainee profile: Username={}", username);

        Trainee trainee = traineeRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Trainee not found with Username: " + username));

        // Update only the profile related fields (we do not touch User entity)
        if (traineeUpdateDto.getAddress() != null)
            trainee.setAddress(traineeUpdateDto.getAddress());
        if (traineeUpdateDto.getDateOfBirth() != null)
            trainee.setDateOfBirth(traineeUpdateDto.getDateOfBirth());

        Trainee updatedTrainee = traineeRepository.save(trainee);
        log.info("Trainee updated successfully: Username={}, Address={}, Date of Birth={}",
                updatedTrainee.getUser().getUsername(), updatedTrainee.getAddress(), updatedTrainee.getDateOfBirth());

        return updatedTrainee;
    }

    public void deleteTrainee(String username) {
        log.info("Attempting to delete trainee with Username={}", username);

        traineeRepository.deleteByUsername(username);


        log.info("Trainee with Username={} successfully deleted", username);
    }
}
