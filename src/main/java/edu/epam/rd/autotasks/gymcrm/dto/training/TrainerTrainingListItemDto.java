package edu.epam.rd.autotasks.gymcrm.dto.training;


import java.time.Duration;
import java.time.LocalDate;

public record TrainerTrainingListItemDto(
        String trainingName,
        LocalDate trainingDate,
        Long trainingTypeId,
        Duration trainingDuration,
        String traineeUsername
) {}
