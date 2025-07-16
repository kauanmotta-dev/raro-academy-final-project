package br.com.raroacademy.service.user;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import br.com.raroacademy.rarohardwares.service.user.UserRecoveryService;

class UserRecoveryServiceTest {

    @InjectMocks
    private UserRecoveryService userRecoveryService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ----- sendEmailRecovery -----

    @Test
    void shouldThrowIfEmailIsInvalid() {
        String invalidEmail = "invalid";

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userRecoveryService.sendEmailRecovery(invalidEmail));

        assertEquals("Invalid email", ex.getMessage());
    }

    @Test
    void shouldThrowIfUserNotFound() {
        String email = "user@example.com";
        when(userRepository.findByEmail(email)).thenReturn(null);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userRecoveryService.sendEmailRecovery(email));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void shouldSendRecoveryEmailSuccessfully() {
        String email = "user@example.com";
        User user = new User();
        user.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(user);
        when(userRepository.save(any())).thenReturn(user);

        userRecoveryService.sendEmailRecovery(email);

        verify(userRepository).save(user);
        verify(emailService).sendRecoveryPasswordEmail(eq(user), anyString());

        assertNotNull(user.getResetPasswordToken());
        assertNotNull(user.getResetPasswordExpiresAt());
    }

    // ----- resetPassword -----

    @Test
    void shouldThrowIfTokenIsInvalid() {
        String token = "invalid";
        when(userRepository.findByResetPasswordToken(token)).thenReturn(null);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userRecoveryService.resetPassword(token, "newPassword"));

        assertEquals("Invalid or expired token", ex.getMessage());
    }

    @Test
    void shouldThrowIfTokenIsExpired() {
        String token = "valid";
        User user = new User();
        user.setResetPasswordExpiresAt(LocalDateTime.now().minusMinutes(1));
        when(userRepository.findByResetPasswordToken(token)).thenReturn(user);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userRecoveryService.resetPassword(token, "newPassword"));

        assertEquals("Invalid or expired token", ex.getMessage());
    }

    @Test
    void shouldThrowIfNewPasswordIsTooShort() {
        String token = "valid";
        User user = new User();
        user.setResetPasswordExpiresAt(LocalDateTime.now().plusHours(1));
        when(userRepository.findByResetPasswordToken(token)).thenReturn(user);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userRecoveryService.resetPassword(token, "123"));

        assertEquals("New password must be at least 6 characters long", ex.getMessage());
    }

    @Test
    void shouldResetPasswordSuccessfully() {
        String token = "valid-token";
        String newPassword = "newSecurePassword";

        User user = new User();
        user.setResetPasswordExpiresAt(LocalDateTime.now().plusHours(1));
        user.setPassword("oldPassword");
        when(userRepository.findByResetPasswordToken(token)).thenReturn(user);

        userRecoveryService.resetPassword(token, newPassword);

        assertNotNull(user.getPassword());
        assertNull(user.getResetPasswordToken());
        assertNull(user.getResetPasswordExpiresAt());

        verify(userRepository).save(user);
    }
}
