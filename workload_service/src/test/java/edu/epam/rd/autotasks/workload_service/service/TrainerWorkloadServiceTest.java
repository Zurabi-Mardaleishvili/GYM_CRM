package edu.epam.rd.autotasks.workload_service.service;

import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadRequest;
import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadResponse;
import edu.epam.rd.autotasks.workload_service.entity.TrainerWorkload;
import edu.epam.rd.autotasks.workload_service.enums.WorkloadUpdateType;
import edu.epam.rd.autotasks.workload_service.repository.TrainerWorkloadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerWorkloadServiceTest {

    @Mock
    private TrainerWorkloadRepository repository;

    @InjectMocks
    private TrainerWorkloadService service;

    private TrainerWorkloadRequest request;
    private String username = "trainer.user";
    private String firstName = "Trainer";
    private String lastName = "User";
    private LocalDate trainingDate = LocalDate.of(2023, 10, 15);
    private long duration = 60L;

    @BeforeEach
    void setUp() {
        request = TrainerWorkloadRequest.builder()
                .username(username)
                .firstName(firstName)
                .lastName(lastName)
                .trainingDate(trainingDate)
                .duration(duration)
                .isActive(true)
                .actionType(WorkloadUpdateType.ADD)
                .build();
    }

    @Test
    void recordWorkload_NewRecord_Success() {
        when(repository.findForUpdate(username, 2023, 10)).thenReturn(Optional.empty());

        service.recordWorkload(request);

        verify(repository).save(any(TrainerWorkload.class));
    }

    @Test
    void recordWorkload_ExistingRecord_AddDuration() {
        TrainerWorkload existing = TrainerWorkload.builder()
                .username(username)
                .trainingYear(2023)
                .trainingMonth(10)
                .trainingDuration(100L)
                .build();
        when(repository.findForUpdate(username, 2023, 10)).thenReturn(Optional.of(existing));

        service.recordWorkload(request);

        assertEquals(160L, existing.getTrainingDuration());
        verify(repository).save(existing);
    }

    @Test
    void recordWorkload_ExistingRecord_DeleteDuration() {
        request.setActionType(WorkloadUpdateType.DELETE);
        TrainerWorkload existing = TrainerWorkload.builder()
                .username(username)
                .trainingYear(2023)
                .trainingMonth(10)
                .trainingDuration(100L)
                .build();
        when(repository.findForUpdate(username, 2023, 10)).thenReturn(Optional.of(existing));

        service.recordWorkload(request);

        assertEquals(40L, existing.getTrainingDuration());
        verify(repository).save(existing);
    }

    @Test
    void recordWorkload_ExistingRecord_DeleteDurationMoreThanCurrent_SetToZero() {
        request.setActionType(WorkloadUpdateType.DELETE);
        request.setDuration(150L);
        TrainerWorkload existing = TrainerWorkload.builder()
                .username(username)
                .trainingYear(2023)
                .trainingMonth(10)
                .trainingDuration(100L)
                .build();
        when(repository.findForUpdate(username, 2023, 10)).thenReturn(Optional.of(existing));

        service.recordWorkload(request);

        assertEquals(0L, existing.getTrainingDuration());
        verify(repository).save(existing);
    }

    @Test
    void recordWorkload_DataIntegrityViolation_RetrySuccess() {
        when(repository.findForUpdate(username, 2023, 10))
                .thenReturn(Optional.empty()) // First attempt
                .thenReturn(Optional.of(TrainerWorkload.builder()
                        .username(username)
                        .trainingYear(2023)
                        .trainingMonth(10)
                        .trainingDuration(0L)
                        .build())); // Second attempt after exception

        when(repository.save(any(TrainerWorkload.class)))
                .thenThrow(new DataIntegrityViolationException("Conflict")) // First attempt fails
                .thenReturn(null); // Second attempt succeeds

        service.recordWorkload(request);

        verify(repository, times(2)).findForUpdate(username, 2023, 10);
        verify(repository, times(2)).save(any(TrainerWorkload.class));
    }

    @Test
    void getWorkload_UserNotFound_ReturnsEmptyResponse() {
        when(repository.findByUsername(username)).thenReturn(Collections.emptyList());

        TrainerWorkloadResponse response = service.getWorkload(username);

        assertEquals(username, response.getUsername());
        assertTrue(response.getYears().isEmpty());
    }

    @Test
    void getWorkload_UserFound_ReturnsWorkload() {
        TrainerWorkload w1 = TrainerWorkload.builder()
                .username(username)
                .firstName(firstName)
                .lastName(lastName)
                .isActive(true)
                .trainingYear(2023)
                .trainingMonth(10)
                .trainingDuration(100L)
                .build();
        TrainerWorkload w2 = TrainerWorkload.builder()
                .username(username)
                .firstName(firstName)
                .lastName(lastName)
                .isActive(true)
                .trainingYear(2023)
                .trainingMonth(11)
                .trainingDuration(120L)
                .build();
        TrainerWorkload w3 = TrainerWorkload.builder()
                .username(username)
                .firstName(firstName)
                .lastName(lastName)
                .isActive(true)
                .trainingYear(2024)
                .trainingMonth(1)
                .trainingDuration(50L)
                .build();

        when(repository.findByUsername(username)).thenReturn(Arrays.asList(w1, w2, w3));

        TrainerWorkloadResponse response = service.getWorkload(username);

        assertEquals(username, response.getUsername());
        assertEquals(firstName, response.getFirstName());
        assertEquals(2, response.getYears().size());
        
        // Year 2023
        assertEquals(2023, response.getYears().get(0).getYear());
        assertEquals(2, response.getYears().get(0).getMonths().size());
        
        // Year 2024
        assertEquals(2024, response.getYears().get(1).getYear());
        assertEquals(1, response.getYears().get(1).getMonths().size());
    }
}
