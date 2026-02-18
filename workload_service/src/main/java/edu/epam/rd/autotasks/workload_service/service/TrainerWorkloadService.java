package edu.epam.rd.autotasks.workload_service.service;

import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadRequest;
import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadResponse;
import edu.epam.rd.autotasks.workload_service.entity.TrainerWorkload;
import edu.epam.rd.autotasks.workload_service.enums.WorkloadUpdateType;
import edu.epam.rd.autotasks.workload_service.repository.TrainerWorkloadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerWorkloadService {
    private final TrainerWorkloadRepository repository;

    @Transactional
    public void recordWorkload(TrainerWorkloadRequest request) {
        // Extract to local variables to avoid repeated getters
        final String username = request.getUsername();
        final int year = request.getTrainingDate().getYear();
        final int month = request.getTrainingDate().getMonthValue();
        final long duration = request.getDuration();
        final WorkloadUpdateType actionType = request.getActionType();
        final String firstName = request.getFirstName();
        final String lastName = request.getLastName();
        final boolean active = request.isActive();

        log.info("Recording workload for trainer: {}, Year={}, Month={}, Duration={}, Action={}",
                username, year, month, duration, actionType);

        long delta = actionType == WorkloadUpdateType.ADD ? duration : -duration;

        try {
            // Lock existing row if present to prevent lost updates
            TrainerWorkload workload = repository.findForUpdate(username, year, month)
                    .orElse(TrainerWorkload.builder()
                            .username(username)
                            .firstName(firstName)
                            .lastName(lastName)
                            .isActive(active)
                            .trainingYear(year)
                            .trainingMonth(month)
                            .trainingDuration(0L)
                            .build());

            workload.setTrainingDuration(Math.max(0, workload.getTrainingDuration() + delta));
            // Update trainer info in case it changed
            workload.setFirstName(firstName);
            workload.setLastName(lastName);
            workload.setActive(active);

            repository.save(workload);
        } catch (DataIntegrityViolationException e) {
            // Handle potential race on insert due to unique constraint: retry with lock and update
            TrainerWorkload workload = repository.findForUpdate(username, year, month)
                    .orElseThrow();
            workload.setTrainingDuration(Math.max(0, workload.getTrainingDuration() + delta));
            workload.setFirstName(firstName);
            workload.setLastName(lastName);
            workload.setActive(active);
            repository.save(workload);
        }

        log.info("Workload successfully recorded for trainer: {}", username);
    }

    public TrainerWorkloadResponse getWorkload(String username) {
        log.info("Fetching workload for trainer: {}", username);
        List<TrainerWorkload> workloads = repository.findByUsername(username);
        if (workloads.isEmpty()) {
            return new TrainerWorkloadResponse(username, "", "", false, new ArrayList<>());
        }

        // Determine the latest record for trainer info (max year, then month)
        TrainerWorkload latest = workloads.stream()
                .max(Comparator.comparingInt(TrainerWorkload::getTrainingYear)
                        .thenComparingInt(TrainerWorkload::getTrainingMonth))
                .orElse(workloads.get(0));

        // Group by year and sort years/months explicitly
        Map<Integer, List<TrainerWorkload>> groupedByYear = workloads.stream()
                .collect(Collectors.groupingBy(TrainerWorkload::getTrainingYear));

        List<TrainerWorkloadResponse.YearlyWorkload> yearlyWorkloads = groupedByYear.entrySet().stream()
                .sorted(Map.Entry.comparingByKey()) // sort years ascending
                .map(yearEntry -> {
                    List<TrainerWorkloadResponse.MonthlyWorkload> monthlyWorkloads = yearEntry.getValue().stream()
                            .sorted(Comparator.comparingInt(TrainerWorkload::getTrainingMonth))
                            .map(w -> new TrainerWorkloadResponse.MonthlyWorkload(w.getTrainingMonth(), w.getTrainingDuration()))
                            .collect(Collectors.toList());
                    return new TrainerWorkloadResponse.YearlyWorkload(yearEntry.getKey(), monthlyWorkloads);
                })
                .collect(Collectors.toList());

        return new TrainerWorkloadResponse(username, latest.getFirstName(), latest.getLastName(), latest.isActive(), yearlyWorkloads);
    }
}
