package edu.epam.rd.autotasks.workload_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "trainer_workload",
        uniqueConstraints = @UniqueConstraint(name = "trainer_workload_user_year_month", columnNames = {"username", "training_year", "training_month"})
)
public class TrainerWorkload {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(name = "training_year", nullable = false)
    private int trainingYear;

    @Column(name = "training_month", nullable = false)
    private int trainingMonth;

    @Column(name = "training_duration", nullable = false)
    private long trainingDuration;
}
