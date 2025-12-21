package edu.epam.rd.autotasks.gymcrm.dto.trainee;

import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerListItemDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

public record TraineeProfileDto(
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String address,
        boolean isActive,
        List<TrainerListItemDto> trainers
) {}