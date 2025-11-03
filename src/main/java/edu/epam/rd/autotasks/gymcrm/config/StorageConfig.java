package edu.epam.rd.autotasks.gymcrm.config;

import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class StorageConfig {
    /*
     * Create a bean of type Map<KEY, ENTITY> for trainer, trainee and training
     * use ConcurrentHashMap as the implementation for memory storage
     */
    @Bean
    public Map<Long, Trainer> trainerStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public Map<Long, Trainee> traineeStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public Map<String, Training> trainingStorage() {
        return new ConcurrentHashMap<>();
    }
}
