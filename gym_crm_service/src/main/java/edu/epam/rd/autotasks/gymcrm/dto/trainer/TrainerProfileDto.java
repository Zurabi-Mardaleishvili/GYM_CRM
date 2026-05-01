package edu.epam.rd.autotasks.gymcrm.dto.trainer;

import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeListItemDto;

import java.util.List;

public record TrainerProfileDto(
        String firstName,
        String lastName,
        Long specializationId,
        boolean isActive,
        List<TraineeListItemDto> trainees
) {}