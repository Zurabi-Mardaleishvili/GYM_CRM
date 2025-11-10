package edu.epam.rd.autotasks.gymcrm.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Trainer extends User{
    private Long trainerId; // primary key for Trainer
    private String specialization;

    public Trainer(Long userId, String firstName, String lastName, String username, String password, String specialization) {
        // User base fields (userId acts as a foreign key reference)
        super(userId, firstName, lastName, username, password, true);

        // Trainer fields
        this.specialization = specialization;
    }
}
