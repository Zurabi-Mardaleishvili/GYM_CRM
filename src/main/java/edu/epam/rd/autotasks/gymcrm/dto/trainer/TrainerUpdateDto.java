package edu.epam.rd.autotasks.gymcrm.dto.trainer;

import jakarta.validation.constraints.NotBlank;

public record TrainerUpdateDto(
        @NotBlank String username,
        @NotBlank String firstName,
        @NotBlank String lastName
) {}
