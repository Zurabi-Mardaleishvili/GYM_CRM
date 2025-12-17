package edu.epam.rd.autotasks.gymcrm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.epam.rd.autotasks.gymcrm.dto.auth.ChangePasswordRequestDto;
import edu.epam.rd.autotasks.gymcrm.dto.auth.CredentialsDto;
import edu.epam.rd.autotasks.gymcrm.service.JwtService;
import edu.epam.rd.autotasks.gymcrm.service.LoginAttemptService;
import edu.epam.rd.autotasks.gymcrm.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private LoginAttemptService loginAttemptService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    @MockBean
    private AuthenticationManager authenticationManager;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void loginSuccess() throws Exception {
        CredentialsDto credentials = new CredentialsDto("user1", "pass123");

        // not blocked
        when(loginAttemptService.isBlocked("user1")).thenReturn(false);
        // authenticate succeeds
        when(authenticationManager.authenticate(any()))
                .thenReturn(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken("user1", "pass123"));
        // load user + jwt generation
        when(userDetailsService.loadUserByUsername("user1"))
                .thenReturn(new org.springframework.security.core.userdetails.User("user1", "pass123", java.util.List.of()));
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isOk());
    }

    @Test
    void loginFailure() throws Exception {
        CredentialsDto credentials = new CredentialsDto("user1", "wrongpass");

        when(loginAttemptService.isBlocked("user1")).thenReturn(false);
        when(authenticationManager.authenticate(any()))
                .thenThrow(new RuntimeException("bad creds"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePasswordSuccess() throws Exception {
        ChangePasswordRequestDto changeRequest = new ChangePasswordRequestDto("user1", "oldpass", "newpass");

        doNothing().when(userService).updatePassword("user1", "newpass");

        mockMvc.perform(put("/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changeRequest)))
                .andExpect(status().isOk());
    }
}
