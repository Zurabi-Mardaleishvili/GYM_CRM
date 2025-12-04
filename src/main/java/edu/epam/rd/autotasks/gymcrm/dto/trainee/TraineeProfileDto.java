package edu.epam.rd.autotasks.gymcrm.dto.trainee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TraineeProfileDto {

    private String firstName;

    private String lastName;

    private LocalDate dateOfBirth;

    private String address;

    private boolean isActive;

    private List<TrainerListItemDto> trainers;
}