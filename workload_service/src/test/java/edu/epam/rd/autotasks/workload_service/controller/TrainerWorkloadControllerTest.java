package edu.epam.rd.autotasks.workload_service.controller;

import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadResponse;
import edu.epam.rd.autotasks.workload_service.service.TrainerWorkloadService;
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
class TrainerWorkloadControllerTest {

    @Mock
    private TrainerWorkloadService service;

    @InjectMocks
    private TrainerWorkloadController controller;

    @Test
    void getFullWorkload_ReturnsResponse() {
        String username = "trainer.user";
        TrainerWorkloadResponse expectedResponse = new TrainerWorkloadResponse(username, "First", "Last", true, new ArrayList<>());
        when(service.getWorkload(username)).thenReturn(expectedResponse);

        ResponseEntity<TrainerWorkloadResponse> response = controller.getFullWorkload(username);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expectedResponse, response.getBody());
    }
}
