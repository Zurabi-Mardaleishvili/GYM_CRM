package edu.epam.rd.autotasks.workload_service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.epam.rd.autotasks.workload_service.dto.WorkloadRequest;
import edu.epam.rd.autotasks.workload_service.service.WorkloadService;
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
class WorkloadListenerTest {

    @Mock
    private WorkloadService workloadService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private WorkloadListener listener;

    @Test
    void receive_Success() throws Exception {
        String payload = "{\"username\":\"trainer.user\"}";
        WorkloadRequest request = new WorkloadRequest();
        when(objectMapper.readValue(eq(payload), eq(WorkloadRequest.class))).thenReturn(request);

        listener.receive(payload);

        verify(workloadService).recordWorkload(request);
    }
}
