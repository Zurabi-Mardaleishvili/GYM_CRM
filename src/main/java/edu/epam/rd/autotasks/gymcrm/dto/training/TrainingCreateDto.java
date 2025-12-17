package edu.epam.rd.autotasks.gymcrm.dto.training;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Duration;
import java.time.LocalDate;

public record TrainingCreateDto(
        @NotNull String traineeUsername,
        @NotNull String trainerUsername,
        @NotBlank String trainingName,
        @NotNull LocalDate trainingDate,
        @NotNull Duration trainingDuration
) {}
