package edu.epam.rd.autotasks.workload_service.repository;

import edu.epam.rd.autotasks.workload_service.entity.TrainerWorkload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainerWorkloadRepository extends JpaRepository<TrainerWorkload, Long> {
    Optional<TrainerWorkload> findByUsernameAndTrainingYearAndTrainingMonth(String username, int year, int month);
    List<TrainerWorkload> findByUsername(String username);
}
