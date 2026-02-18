package edu.epam.rd.autotasks.gymcrm.service;


import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerWorkloadRequest;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import edu.epam.rd.autotasks.gymcrm.enums.WorkloadUpdateType;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class WorkloadService {

    private final JmsTemplate jmsTemplate;

    @CircuitBreaker(name = "workloadService", fallbackMethod = "fallbackNotifyWorkload")
    @Retry(name = "workloadService")
    public void notifyWorkloadService(Training training, WorkloadUpdateType updateType) {
        var trainerUser = training.getTrainer().getUser();
        var trainingDate = training.getTrainingDate();
        var trainingDurationMinutes = training.getTrainingDuration().toMinutes();

        var request = new TrainerWorkloadRequest(
                trainerUser.getUsername(),
                trainerUser.getFirstName(),
                trainerUser.getLastName(),
                trainerUser.isActive(),
                trainingDate,
                trainingDurationMinutes,
                updateType
        );

        // Send the request to the workload queue
        jmsTemplate.convertAndSend("trainer.workload.queue", request);
        log.info("Message sent to queue: {}", request);
    }

    public void fallbackNotifyWorkload(Training training, WorkloadUpdateType updateType, Throwable t) {
        log.error("Failed to notify workload-service for {} of update type {}: {}",
                training.getTrainingName(), updateType.toString(), t.getMessage());
    }
}
