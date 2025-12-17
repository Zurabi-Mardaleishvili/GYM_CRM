package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.entity.User;
import edu.epam.rd.autotasks.gymcrm.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeAll
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void resetMocks() {
        org.mockito.Mockito.reset(userRepository, passwordEncoder);
    }

    @Test
    @Order(1)
    void updatePassword_ShouldEncodePasswordAndUpdateUser() {
        User user = new User();
        user.setUsername("john.doe");
        user.setPassword("oldPassword");

        when(userRepository.findByUsername("john.doe")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPassword")).thenReturn("encodedNewPassword");

        userService.updatePassword("john.doe", "newPassword");

        assertEquals("encodedNewPassword", user.getPassword());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @Order(2)
    void updatePassword_ShouldDoNothing_WhenUserNotFound() {
        when(userRepository.findByUsername("john.doe")).thenReturn(Optional.empty());

        userService.updatePassword("john.doe", "newPassword");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @Order(3)
    void updateActiveStatus_ShouldUpdateUserStatus() {
        User user = new User();
        user.setUsername("john.doe");
        user.setActive(false);

        when(userRepository.findByUsername("john.doe")).thenReturn(Optional.of(user));

        userService.updateActiveStatus("john.doe", true);

        assertTrue(user.isActive());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @Order(4)
    void updateActiveStatus_ShouldDoNothing_WhenUserNotFound() {
        when(userRepository.findByUsername("john.doe")).thenReturn(Optional.empty());

        userService.updateActiveStatus("john.doe", true);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @Order(5)
    void generateUsername_ShouldReturnAvailableUsername() {
        when(userRepository.existsByUsername("John.Doe")).thenReturn(false);

        String username = userService.generateUsername("John", "Doe");

        assertEquals("John.Doe", username);
    }

    @Test
    @Order(6)
    void generateUsername_ShouldReturnUniqueUsername_WhenNameIsTaken() {
        when(userRepository.existsByUsername("John.Doe")).thenReturn(true);
        when(userRepository.existsByUsername("John.Doe1")).thenReturn(false);

        String username = userService.generateUsername("John", "Doe");

        assertEquals("John.Doe1", username);
    }

    @Test
    @Order(7)
    void generatePassword_ShouldReturnEncodedPassword() {
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        String password = userService.hashPassword(
                userService.generateRawPassword()
        );

        assertEquals("encodedPassword", password);
        verify(passwordEncoder, times(1)).encode(anyString());
    }
}
