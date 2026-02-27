package edu.epam.rd.autotasks.workload_service.service;

import edu.epam.rd.autotasks.workload_service.dto.WorkloadRequest;
import edu.epam.rd.autotasks.workload_service.dto.WorkloadResponse;
import edu.epam.rd.autotasks.workload_service.enums.WorkloadUpdateType;
import edu.epam.rd.autotasks.workload_service.model.Workload;
import edu.epam.rd.autotasks.workload_service.repository.WorkloadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkloadServiceTest {

    @Mock
    private WorkloadRepository repository;

    @InjectMocks
    private WorkloadService service;

    private WorkloadRequest request;
    private String username = "trainer.user";
    private String firstName = "Trainer";
    private String lastName = "User";
    private LocalDate trainingDate = LocalDate.of(2023, 10, 15);
    private long duration = 60L;

    @BeforeEach
    void setUp() {
        request = WorkloadRequest.builder()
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
        when(repository.findByUsername(username)).thenReturn(Optional.empty());

        service.recordWorkload(request);

        verify(repository).save(any(Workload.class));
    }

    @Test
    void recordWorkload_ExistingRecord_AddDuration() {
        Workload existing = new Workload();
        existing.setUsername(username);
        existing.setYears(new ArrayList<>());
        
        Workload.YearSummary yearSummary = new Workload.YearSummary();
        yearSummary.setYear(2023);
        yearSummary.setMonths(new ArrayList<>());
        
        Workload.MonthSummary monthSummary = new Workload.MonthSummary();
        monthSummary.setMonth(10);
        monthSummary.setTrainingDurationMinutes(100);
        
        yearSummary.getMonths().add(monthSummary);
        existing.getYears().add(yearSummary);

        when(repository.findByUsername(username)).thenReturn(Optional.of(existing));

        service.recordWorkload(request);

        assertEquals(160, monthSummary.getTrainingDurationMinutes());
        verify(repository).save(existing);
    }

    @Test
    void recordWorkload_ExistingRecord_DeleteDuration() {
        request.setActionType(WorkloadUpdateType.DELETE);
        Workload existing = new Workload();
        existing.setUsername(username);
        existing.setYears(new ArrayList<>());
        
        Workload.YearSummary yearSummary = new Workload.YearSummary();
        yearSummary.setYear(2023);
        yearSummary.setMonths(new ArrayList<>());
        
        Workload.MonthSummary monthSummary = new Workload.MonthSummary();
        monthSummary.setMonth(10);
        monthSummary.setTrainingDurationMinutes(100);
        
        yearSummary.getMonths().add(monthSummary);
        existing.getYears().add(yearSummary);

        when(repository.findByUsername(username)).thenReturn(Optional.of(existing));

        service.recordWorkload(request);

        assertEquals(40, monthSummary.getTrainingDurationMinutes());
        verify(repository).save(existing);
    }

    @Test
    void getWorkload_UserNotFound_ReturnsEmptyOptional() {
        when(repository.findByUsername(username)).thenReturn(Optional.empty());

        Optional<WorkloadResponse> response = service.getWorkload(username);

        assertFalse(response.isPresent());
    }

    @Test
    void getWorkload_UserFound_ReturnsWorkload() {
        Workload workload = new Workload();
        workload.setUsername(username);
        workload.setFirstName(firstName);
        workload.setLastName(lastName);
        workload.setActive(true);
        workload.setYears(new ArrayList<>());

        Workload.YearSummary year2023 = new Workload.YearSummary();
        year2023.setYear(2023);
        year2023.setMonths(new ArrayList<>());
        
        Workload.MonthSummary month10 = new Workload.MonthSummary();
        month10.setMonth(10);
        month10.setTrainingDurationMinutes(100);
        
        Workload.MonthSummary month11 = new Workload.MonthSummary();
        month11.setMonth(11);
        month11.setTrainingDurationMinutes(120);
        
        year2023.getMonths().add(month10);
        year2023.getMonths().add(month11);
        
        Workload.YearSummary year2024 = new Workload.YearSummary();
        year2024.setYear(2024);
        year2024.setMonths(new ArrayList<>());
        
        Workload.MonthSummary month1 = new Workload.MonthSummary();
        month1.setMonth(1);
        month1.setTrainingDurationMinutes(50);
        
        year2024.getMonths().add(month1);
        
        workload.getYears().add(year2023);
        workload.getYears().add(year2024);

        when(repository.findByUsername(username)).thenReturn(Optional.of(workload));

        Optional<WorkloadResponse> response = service.getWorkload(username);

        assertTrue(response.isPresent());
        assertEquals(username, response.get().getUsername());
        assertEquals(firstName, response.get().getFirstName());
        assertEquals(2, response.get().getYears().size());
        
        // Year 2023
        assertEquals(2023, response.get().getYears().get(0).getYear());
        assertEquals(2, response.get().getYears().get(0).getMonths().size());
        
        // Year 2024
        assertEquals(2024, response.get().getYears().get(1).getYear());
        assertEquals(1, response.get().getYears().get(1).getMonths().size());
    }
}
