package edu.epam.rd.autotasks.gymcrm.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequestDto(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String newPassword
) {}