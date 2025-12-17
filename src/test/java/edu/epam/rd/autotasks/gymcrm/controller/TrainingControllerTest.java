package edu.epam.rd.autotasks.gymcrm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.epam.rd.autotasks.gymcrm.dto.training.TrainingCreateDto;
import edu.epam.rd.autotasks.gymcrm.entity.Training;
import edu.epam.rd.autotasks.gymcrm.exception.InvalidCredentialsException;
import edu.epam.rd.autotasks.gymcrm.service.TrainingService;
import edu.epam.rd.autotasks.gymcrm.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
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

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createTrainingSuccess() throws Exception {
        TrainingCreateDto dto = new TrainingCreateDto();
        dto.setTrainerUsername("trainer1");

        doNothing().when(userService).authenticate("trainer1", "pass");
        doNothing().when(userService).assertIdentity("trainer1", "trainer1");
        doReturn(
                new Training()
        ).when(trainingService).createTraining(dto);

        mockMvc.perform(post("/trainings")
                        .header("X-Username", "trainer1")
                        .header("X-Password", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    void createTrainingUnauthorized() throws Exception {
        TrainingCreateDto dto = new TrainingCreateDto();
        dto.setTrainerUsername("trainer1");

        doThrow(new InvalidCredentialsException()).when(userService).authenticate("trainer1", "wrong");

        mockMvc.perform(post("/trainings")
                        .header("X-Username", "trainer1")
                        .header("X-Password", "wrong")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createTrainingForbidden() throws Exception {
        TrainingCreateDto dto = new TrainingCreateDto();
        dto.setTrainerUsername("trainer1");

        doNothing().when(userService).authenticate("userX", "pass");
        doThrow(new InvalidCredentialsException()).when(userService).assertIdentity("userX", "trainer1");

        mockMvc.perform(post("/trainings")
                        .header("X-Username", "userX")
                        .header("X-Password", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }
}
