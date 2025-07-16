package br.com.raroacademy.service.user;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.user.UserConfirmationService;

@ExtendWith(MockitoExtension.class)
class UserConfirmationServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserConfirmationService userConfirmationService;

    private static final String TOKEN = "valid-token";

    private User user;

    @BeforeEach
    void setup() {
        user = new User();
        user.setActive(false);
        user.setConfirmationToken(TOKEN);
        user.setConfirmationTokenExpiresAt(LocalDateTime.now().plusHours(1));
    }

    @Test
    void confirmAccount_shouldThrow_whenUserNotFound() {
        when(userRepository.findByConfirmationToken(TOKEN)).thenReturn(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userConfirmationService.confirmAccount(TOKEN);
        });

        assertEquals("Invalid activation token", exception.getMessage());
    }

    @Test
    void confirmAccount_shouldThrow_whenUserAlreadyActive() {
        user.setActive(true);
        when(userRepository.findByConfirmationToken(TOKEN)).thenReturn(user);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userConfirmationService.confirmAccount(TOKEN);
        });

        assertEquals("Account is already active", exception.getMessage());
    }

    @Test
    void confirmAccount_shouldThrow_whenTokenExpired() {
        user.setConfirmationTokenExpiresAt(LocalDateTime.now().minusMinutes(1));
        when(userRepository.findByConfirmationToken(TOKEN)).thenReturn(user);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userConfirmationService.confirmAccount(TOKEN);
        });

        assertEquals("Activation token expired", exception.getMessage());
    }

    @Test
    void confirmAccount_shouldActivateUser_whenValidToken() {
        when(userRepository.findByConfirmationToken(TOKEN)).thenReturn(user);

        userConfirmationService.confirmAccount(TOKEN);

        assertTrue(user.getActive());
        assertNull(user.getConfirmationToken());
        assertNull(user.getConfirmationTokenExpiresAt());

        verify(userRepository, times(1)).save(user);
    }
}
