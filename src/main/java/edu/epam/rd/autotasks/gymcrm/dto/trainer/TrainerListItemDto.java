package edu.epam.rd.autotasks.gymcrm.dto.trainer;


public record TrainerListItemDto(
        String username,
        String firstName,
        String lastName,
        Long specializationId
) {}
