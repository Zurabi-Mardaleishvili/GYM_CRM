package edu.epam.rd.autotasks.gymcrm.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "trainers")
public class Trainer extends User{

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long trainerId; // primary key for Trainer
    private String specialization;

    public Trainer(Long userId, String firstName, String lastName, String username, String password, String specialization) {
        super(userId, firstName, lastName, username, password, true);
        this.specialization = specialization;
    }
}
