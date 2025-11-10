package edu.epam.rd.autotasks.gymcrm.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Training {
    // Relationship keys
    private Long traineeId;
    private Long trainerId;


    private String trainingName;
    private TrainingType trainingTypeName;
    private LocalDate trainingDate;
    private Duration trainingDuration;
}
