package edu.epam.rd.autotasks.gymcrm.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class Trainee extends User{
    private Long traineeId; // primary key for Trainee
    private LocalDate dateOfBirth;
    private String address;

    public Trainee(Long userId, String firstName, String lastName, String username, String password, LocalDate dateOfBirth, String address) {
        // User base fields (userId acts as a foreign key reference)
        super(userId, firstName, lastName, username, password, true);

        // Trainee fields
        this.dateOfBirth = dateOfBirth;
        this.address = address;
    }
}
