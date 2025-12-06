package edu.epam.rd.autotasks.gymcrm.dto.training;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TraineeTrainingListItemDto {
    private String trainingName;

    private LocalDate trainingDate;

    private Long trainingTypeId;

    private Duration trainingDuration;

    private String trainerUsername;
}
