package edu.epam.rd.autotasks.gymcrm.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class UserService {

    private PasswordEncoder passwordEncoder;

    // Class level attributes for generation
    private final AtomicLong userIdCounter = new AtomicLong(1);
    private final AtomicLong traineeIdCounter = new AtomicLong(1);
    private final AtomicLong trainerIdCounter = new AtomicLong(1);
    private final SecureRandom random = new SecureRandom();

    @Autowired
    public void setPasswordEncoder(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }


    public long generateUserId() {
        long id = this.userIdCounter.getAndIncrement();
        log.info("Generated new User ID: {}", id);
        return id;
    }

    // utility methods
    public long generateTraineeId() {
        long id = this.traineeIdCounter.getAndIncrement();
        log.info("Generated new Trainee ID: {}", id);
        return id;
    }

    // utility methods
    public long generateTrainerId() {
        long id = this.trainerIdCounter.getAndIncrement();
        log.info("Generated new Trainer ID: {}", id);
        return id;
    }

    public String generatePassword() {
        // characters allowed in password
        String allowedChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+<>?";

        // generate random password of length 10
        String rawPassword = this.random.ints(10, 0, allowedChars.length())
                .mapToObj(allowedChars::charAt) // Convert indices to characters
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append).toString();

        String hashedPassword = passwordEncoder.encode(rawPassword);
        log.info("Generated and encoded password for new user");

        return hashedPassword;
    }
}
