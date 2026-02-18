package edu.epam.rd.autotasks.workload_service.repository;

import edu.epam.rd.autotasks.workload_service.entity.TrainerWorkload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrainerWorkloadRepository extends JpaRepository<TrainerWorkload, Long> {
    Optional<TrainerWorkload> findByUsernameAndTrainingYearAndTrainingMonth(String username, int year, int month);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TrainerWorkload t where t.username = :username and t.trainingYear = :year and t.trainingMonth = :month")
    Optional<TrainerWorkload> findForUpdate(@Param("username") String username, @Param("year") int year, @Param("month") int month);

    List<TrainerWorkload> findByUsername(String username);
}
