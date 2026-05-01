package edu.epam.rd.autotasks.workload_service.repository;

import edu.epam.rd.autotasks.workload_service.model.Workload;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkloadRepository extends MongoRepository<Workload, String> {
    Optional<Workload> findByUsername(String username);
}
