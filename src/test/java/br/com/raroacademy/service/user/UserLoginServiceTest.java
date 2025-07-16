package br.com.raroacademy.service.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.user.UserLoginService;

class UserLoginServiceTest {

    @InjectMocks
    private UserLoginService userLoginService;

    @Mock
    private UserRepository userRepository;

    @Spy
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldLoginSuccessfully() {
        String email = "john@example.com";
        String rawPassword = "123456";
        String encodedPassword = new BCryptPasswordEncoder().encode(rawPassword);

        User user = new User();
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setActive(true);

        when(userRepository.findByEmail(email)).thenReturn(user);

        String token = userLoginService.login(email, rawPassword);

        assertNotNull(token);
        assertTrue(token instanceof String && !token.isBlank());
    }

    @Test
    void shouldThrowIfEmailInvalid() {
        String invalidEmail = "invalid-email";

        var exception = assertThrows(IllegalArgumentException.class,
                () -> userLoginService.login(invalidEmail, "password"));

        assertEquals("Invalid email", exception.getMessage());
    }

    @Test
    void shouldThrowIfUserNotFound() {
        String email = "user@example.com";

        when(userRepository.findByEmail(email)).thenReturn(null);

        var exception = assertThrows(IllegalArgumentException.class,
                () -> userLoginService.login(email, "password"));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void shouldThrowIfAccountNotActivated() {
        String email = "john@example.com";
        User user = new User();
        user.setEmail(email);
        user.setActive(false);

        when(userRepository.findByEmail(email)).thenReturn(user);

        var exception = assertThrows(IllegalArgumentException.class,
                () -> userLoginService.login(email, "password"));

        assertEquals("Account has not been activated", exception.getMessage());
    }

    @Test
    void shouldThrowIfPasswordInvalid() {
        String email = "john@example.com";
        String encodedPassword = new BCryptPasswordEncoder().encode("correctPassword");

        User user = new User();
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setActive(true);

        when(userRepository.findByEmail(email)).thenReturn(user);

        var exception = assertThrows(IllegalArgumentException.class,
                () -> userLoginService.login(email, "wrongPassword"));

        assertEquals("Invalid password", exception.getMessage());
    }
}
