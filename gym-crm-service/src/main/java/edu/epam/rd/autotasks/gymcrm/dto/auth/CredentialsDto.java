package edu.epam.rd.autotasks.gymcrm.dto.auth;


import jakarta.validation.constraints.NotBlank;

public record CredentialsDto(
        @NotBlank String username,
        @NotBlank String password
) {}
