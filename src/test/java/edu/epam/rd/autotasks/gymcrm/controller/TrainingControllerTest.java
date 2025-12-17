package edu.epam.rd.autotasks.gymcrm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.epam.rd.autotasks.gymcrm.dto.training.TrainingCreateDto;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import edu.epam.rd.autotasks.gymcrm.filter.JwtAuthFilter;
import edu.epam.rd.autotasks.gymcrm.service.TrainingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrainingController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
class TrainingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TrainingService trainingService;

    // Security-related beans required by SecurityConfig
    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private UserDetailsService userDetailsService;


    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createTrainingSuccess() throws Exception {
        TrainingCreateDto dto = new TrainingCreateDto(
                "trainee1", "trainer1", "Workout A",
                java.time.LocalDate.parse("2025-01-01"), java.time.Duration.ofMinutes(60)
        );

        doReturn(new Training()).when(trainingService).createTraining(dto);

        mockMvc.perform(post("/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    void createTraining_BodyValidationErrorsHandled() throws Exception {
        // Missing required fields should yield 400 from Spring validation if enabled.
        // Here we just send an empty JSON to ensure controller path exists.
        mockMvc.perform(post("/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
