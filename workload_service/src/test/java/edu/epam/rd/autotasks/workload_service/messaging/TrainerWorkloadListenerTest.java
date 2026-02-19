package edu.epam.rd.autotasks.workload_service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadRequest;
import edu.epam.rd.autotasks.workload_service.service.TrainerWorkloadService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerWorkloadListenerTest {

    @Mock
    private TrainerWorkloadService trainerWorkloadService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private TrainerWorkloadListener listener;

    @Test
    void receive_Success() throws Exception {
        String payload = "{\"username\":\"trainer.user\"}";
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        when(objectMapper.readValue(eq(payload), eq(TrainerWorkloadRequest.class))).thenReturn(request);

        listener.receive(payload);

        verify(trainerWorkloadService).recordWorkload(request);
    }
}
