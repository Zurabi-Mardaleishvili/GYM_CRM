package edu.epam.rd.autotasks.gymcrm.dao;

import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import edu.epam.rd.autotasks.gymcrm.entity.User;
import edu.epam.rd.autotasks.gymcrm.storage.MemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class UserDao {
    private final Map<Long, Trainer> trainerStorage;
    private final Map<Long, Trainee> traineeStorage;

    // Class level attributes for generation
    private final AtomicLong userIdGenerator = new AtomicLong(1);
    private final SecureRandom random = new SecureRandom();

    @Autowired
    public UserDao(MemoryStorage memoryStorage) {
        this.trainerStorage = memoryStorage.getTrainerStorage();
        this.traineeStorage = memoryStorage.getTraineeStorage();
    }

    public User createUser(String firstName, String lastName) {
        // generate userId, username, and password
        Long userId = generateUserId();
        String username = generateUsername(firstName, lastName);
        String password = generatePassword();

        // create and return User object which will be injected as Trainer or Trainee
        return new User(userId, firstName, lastName, username, password, true);
    }

    // utility methods
    protected Long generateUserId() {
        // increment userId by 1 for each new user
        return this.userIdGenerator.getAndIncrement();
    }

    protected boolean isUsernameTaken(String username) {
        // checks if username is taken in either Trainer or Trainee storage
        return this.traineeStorage.values().stream().anyMatch(t -> t.getUser().getUsername().equals(username)) ||
                this.trainerStorage.values().stream().anyMatch(t -> t.getUser().getUsername().equals(username));
    }

    protected String generateUsername(String firstName, String lastName) {
        // generate username based on first and last name + number if username is taken
        String base = firstName + "." + lastName;
        String username = base;
        int counter = 1;

        while (isUsernameTaken(username)) {
            username = base + counter;
            counter++;
        }

        return username;
    }

    protected String generatePassword() {
        // generate random password of length 10 with alphanumeric and special characters
        String allowedChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+<>?";

        return this.random.ints(10, 0, allowedChars.length()).mapToObj(allowedChars::charAt) // Convert indices to characters
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append).toString();
    }
}
