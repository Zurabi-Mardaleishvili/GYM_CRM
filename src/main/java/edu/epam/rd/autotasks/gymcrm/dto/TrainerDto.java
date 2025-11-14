package edu.epam.rd.autotasks.gymcrm.dto;


import edu.epam.rd.autotasks.gymcrm.entity.TrainingType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrainerDto {
    private String firstName;
    private String lastName;
    private String specialization;
}
