package edu.epam.rd.autotasks.workload_service.controller;

import edu.epam.rd.autotasks.workload_service.dto.WorkloadResponse;
import edu.epam.rd.autotasks.workload_service.service.WorkloadService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkloadControllerTest {

    @Mock
    private WorkloadService service;

    @InjectMocks
    private WorkloadController controller;

    @Test
    void getFullWorkload_ReturnsResponse() {
        String username = "trainer.user";
        WorkloadResponse expectedResponse = new WorkloadResponse(username, "First", "Last", true, new ArrayList<>());
        when(service.getWorkload(username)).thenReturn(java.util.Optional.of(expectedResponse));

        ResponseEntity<WorkloadResponse> response = controller.getFullWorkload(username);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expectedResponse, response.getBody());
    }
}
