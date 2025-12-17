package edu.epam.rd.autotasks.gymcrm.dto.trainer;

import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeListItemDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrainerProfileDto {

    private String firstName;

    private String lastName;

    private Long specializationId;

    private boolean isActive;

    private List<TraineeListItemDto> trainees;
}