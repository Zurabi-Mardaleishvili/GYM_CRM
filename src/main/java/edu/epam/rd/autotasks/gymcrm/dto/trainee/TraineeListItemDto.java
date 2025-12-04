package edu.epam.rd.autotasks.gymcrm.dto.trainee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TraineeListItemDto {
    private String username;

    private String firstName;

    private String lastName;
}
