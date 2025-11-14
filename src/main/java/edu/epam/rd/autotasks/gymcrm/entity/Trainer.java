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

    @ManyToOne
    @JoinColumn(name = "training_type_id", nullable = false)
    private TrainingType specialization;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    public Trainer(User user, TrainingType specialization) {
        this.user=user;
        this.specialization = specialization;
    }
}
