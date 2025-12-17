package edu.epam.rd.autotasks.gymcrm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeCreateDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeProfileDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainee.TraineeUpdateDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerListItemDto;
import edu.epam.rd.autotasks.gymcrm.dto.training.TraineeTrainingListItemDto;
import edu.epam.rd.autotasks.gymcrm.filter.JwtAuthFilter;
import edu.epam.rd.autotasks.gymcrm.service.TraineeService;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TraineeController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
class TraineeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TraineeService traineeService;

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

    private final String username = "trainee1";
    private final String password = "pass";

    @Test
    void createTrainee() throws Exception {
        TraineeCreateDto createDto = new TraineeCreateDto("John", "Doe", LocalDate.parse("2000-01-15"), "123 Main St");
        TraineeService.TraineeCreateResponse response = new TraineeService.TraineeCreateResponse("trainee1", "rawPass");

        when(traineeService.createTrainee(any())).thenReturn(response);

        mockMvc.perform(post("/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("trainee1"));
    }

    @Test
    void getTraineeProfile() throws Exception {
        TraineeProfileDto profile = new TraineeProfileDto("John", "Doe", LocalDate.parse("2000-01-15"), "123 Main St", true, List.of());

        when(traineeService.getTraineeProfile(username)).thenReturn(Optional.of(profile));

        mockMvc.perform(get("/trainees/{username}", username))
                .andExpect(status().isOk());
    }

    @Test
    void updateTraineeProfile() throws Exception {
        TraineeUpdateDto updateDto = new TraineeUpdateDto(username, "John", "Doe", null, null);
        TraineeProfileDto updated = new TraineeProfileDto("John", "Doe", LocalDate.parse("2000-01-15"), "123 Main St", true, List.of());

        when(traineeService.updateTraineeProfile(updateDto)).thenReturn(Optional.of(updated));

        mockMvc.perform(put("/trainees/{username}", username)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteTrainee() throws Exception {
        doNothing().when(traineeService).deleteTrainee(username);

        mockMvc.perform(delete("/trainees/{username}", username))
                .andExpect(status().isOk());
    }

    @Test
    void activateDeactivateTrainee() throws Exception {
        doNothing().when(userService).updateActiveStatus(username, true);

        mockMvc.perform(patch("/trainees/{username}?isActive=true", username))
                .andExpect(status().isOk());
    }

    @Test
    void getTraineeTrainings() throws Exception {
        TraineeTrainingListItemDto training = new TraineeTrainingListItemDto(
                "Workout A", LocalDate.parse("2025-01-01"), 1L, java.time.Duration.ofMinutes(60), "trainer1"
        );

        when(trainingService.getTraineeTrainings(any(), any(), any(), any(), any()))
                .thenReturn(List.of(training));

        mockMvc.perform(get("/trainees/{username}/trainings", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainerUsername").value("trainer1"));
    }

    @Test
    void getUnassignedTrainers() throws Exception {
        TrainerListItemDto trainer = new TrainerListItemDto("trainer1", "T1", "L1", 1L);

        when(trainerService.getUnassignedTrainers(username)).thenReturn(List.of(trainer));

        mockMvc.perform(get("/trainees/{username}/unassigned-trainers", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("trainer1"));
    }
}
