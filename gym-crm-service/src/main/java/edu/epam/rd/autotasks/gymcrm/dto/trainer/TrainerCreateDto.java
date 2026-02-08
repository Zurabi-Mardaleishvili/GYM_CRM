package edu.epam.rd.autotasks.gymcrm.dto.trainer;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TrainerCreateDto(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull Long specializationId
) {}
