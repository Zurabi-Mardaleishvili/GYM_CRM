package edu.epam.rd.autotasks.gymcrm.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class UserServiceTest {
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService();
        userService.setPasswordEncoder(passwordEncoder);
    }

    @Test
    void generateTraineeId_ShouldReturnIncrementalIds() {
        long id1 = userService.generateTraineeId();
        long id2 = userService.generateTraineeId();
        assertEquals(1L, id1);
        assertEquals(2L, id2);
    }

    @Test
    void generateTrainerId_ShouldReturnIncrementalIds() {
        long id1 = userService.generateTrainerId();
        long id2 = userService.generateTrainerId();
        assertEquals(1L, id1);
        assertEquals(2L, id2);
    }

    @Test
    void generatePassword_ShouldReturnEncodedPassword() {
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        String password = userService.generatePassword();
        assertEquals("encodedPassword", password);

        verify(passwordEncoder, times(1)).encode(anyString());
    }
}
