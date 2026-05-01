package edu.epam.rd.autotasks.gymcrm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerCreateDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerProfileDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerUpdateDto;
import edu.epam.rd.autotasks.gymcrm.dto.training.TrainerTrainingListItemDto;
import edu.epam.rd.autotasks.gymcrm.filter.JwtAuthFilter;
import edu.epam.rd.autotasks.gymcrm.service.TrainerService;
import edu.epam.rd.autotasks.gymcrm.service.TrainingService;
import edu.epam.rd.autotasks.gymcrm.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrainerController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
class TrainerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TrainerService trainerService;

    @MockBean
    private TrainingService trainingService;

    @MockBean
    private UserService userService;

    // Security-related beans required by SecurityConfig
    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private UserDetailsService userDetailsService;

    private final String username = "trainer1";
    private final String password = "pass";

    @Test
    void createTrainer() throws Exception {
        TrainerCreateDto createDto = new TrainerCreateDto("John", "Doe", 1L);
        TrainerService.TrainerCreateResponse response = new TrainerService.TrainerCreateResponse(username, "rawPass");

        when(trainerService.createTrainer(any())).thenReturn(response);

        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username));
    }

    @Test
    void getTrainerProfile() throws Exception {
        TrainerProfileDto profile = new TrainerProfileDto("John", "Doe", 1L, true, List.of());

        when(trainerService.getTrainerProfile(username)).thenReturn(Optional.of(profile));

        mockMvc.perform(get("/trainers/{username}", username))
                .andExpect(status().isOk());
    }

    @Test
    void updateTrainerProfile() throws Exception {
        TrainerUpdateDto updateDto = new TrainerUpdateDto("John", "Doe");
        TrainerProfileDto updated = new TrainerProfileDto("John", "Doe", 1L, true, List.of());

        when(trainerService.updateTrainerProfile(username, updateDto)).thenReturn(Optional.of(updated));

        mockMvc.perform(put("/trainers/{username}", username)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk());
    }

    @Test
    void activateDeactivateTrainer() throws Exception {
        doNothing().when(userService).updateActiveStatus(username, true);

        mockMvc.perform(patch("/trainers/{username}?isActive=true", username))
                .andExpect(status().isOk());
    }

    @Test
    void getTrainerTrainings() throws Exception {
        TrainerTrainingListItemDto training = new TrainerTrainingListItemDto(
                "Workout A", java.time.LocalDate.parse("2025-01-01"), 1L, java.time.Duration.ofMinutes(45), "traineeX"
        );

        when(trainingService.getTrainerTrainings(any(), any(), any(), any()))
                .thenReturn(List.of(training));

        mockMvc.perform(get("/trainers/{username}/trainings", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].traineeUsername").value("traineeX"));
    }
}
