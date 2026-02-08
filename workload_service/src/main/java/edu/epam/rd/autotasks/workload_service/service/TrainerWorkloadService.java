package edu.epam.rd.autotasks.workload_service.service;

import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadRequest;
import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadResponse;
import edu.epam.rd.autotasks.workload_service.entity.TrainerWorkload;
import edu.epam.rd.autotasks.workload_service.enums.WorkloadUpdateType;
import edu.epam.rd.autotasks.workload_service.repository.TrainerWorkloadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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
        log.info("Recording workload for trainer: {}, Year={}, Month={}, Duration={}, Action={}",
                request.getUsername(),
                request.getTrainingDate().getYear(),
                request.getTrainingDate().getMonthValue(),
                request.getDuration(),
                request.getActionType());

        int year = request.getTrainingDate().getYear();
        int month = request.getTrainingDate().getMonthValue();

        TrainerWorkload workload = repository.findByUsernameAndTrainingYearAndTrainingMonth(
                request.getUsername(), year, month)
                .orElse(TrainerWorkload.builder()
                        .username(request.getUsername())
                        .firstName(request.getFirstName())
                        .lastName(request.getLastName())
                        .isActive(request.isActive())
                        .trainingYear(year)
                        .trainingMonth(month)
                        .trainingDuration(0L)
                        .build());

        long delta = request.getActionType() == WorkloadUpdateType.ADD ? request.getDuration() : -request.getDuration();
        workload.setTrainingDuration(Math.max(0, workload.getTrainingDuration() + delta));
        
        // Update trainer info in case it changed
        workload.setFirstName(request.getFirstName());
        workload.setLastName(request.getLastName());
        workload.setActive(request.isActive());

        repository.save(workload);
        log.info("Workload successfully recorded for trainer: {}", request.getUsername());
    }

    public TrainerWorkloadResponse getWorkload(String username) {
        log.info("Fetching workload for trainer: {}", username);
        List<TrainerWorkload> workloads = repository.findByUsername(username);
        if (workloads.isEmpty()) {
            return new TrainerWorkloadResponse(username, "", "", false, new ArrayList<>());
        }

        TrainerWorkload first = workloads.get(0);
        
        Map<Integer, List<TrainerWorkload>> groupedByYear = workloads.stream()
                .collect(Collectors.groupingBy(TrainerWorkload::getTrainingYear));

        List<TrainerWorkloadResponse.YearlyWorkload> yearlyWorkloads = groupedByYear.entrySet().stream()
                .map(yearEntry -> {
                    List<TrainerWorkloadResponse.MonthlyWorkload> monthlyWorkloads = yearEntry.getValue().stream()
                            .map(w -> new TrainerWorkloadResponse.MonthlyWorkload(w.getTrainingMonth(), w.getTrainingDuration()))
                            .collect(Collectors.toList());
                    return new TrainerWorkloadResponse.YearlyWorkload(yearEntry.getKey(), monthlyWorkloads);
                })
                .collect(Collectors.toList());

        return new TrainerWorkloadResponse(username, first.getFirstName(), first.getLastName(), first.isActive(), yearlyWorkloads);
    }
}
