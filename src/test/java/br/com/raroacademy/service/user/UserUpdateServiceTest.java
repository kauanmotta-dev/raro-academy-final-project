package br.com.raroacademy.service.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import br.com.raroacademy.rarohardwares.controller.user.dto.UpdateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.user.UserUpdateService;

class UserUpdateServiceTest {

    @InjectMocks
    private UserUpdateService userUpdateService;

    @Mock
    private UserRepository userRepository;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldThrowIfUserNotFound() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(null);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userUpdateService.updateUser("notfound@example.com", mock(UpdateUserRequestDTO.class)));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void shouldUpdateNameIfValid() {
        User user = new User();
        user.setName("Old Name");

        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO("New Name", null, null);

        userUpdateService.updateUser("user@example.com", dto);

        assertEquals("New Name", user.getName());
        verify(userRepository).save(user);
    }

    @Test
    void shouldNotUpdateNameIfTooShort() {
        User user = new User();
        user.setName("Old Name");

        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO("ab", null, null);

        userUpdateService.updateUser("user@example.com", dto);

        assertEquals("Old Name", user.getName());
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowIfOnlyOldPasswordProvided() {
        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO(null, "oldpass", null);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userUpdateService.updateUser("user@example.com", dto));

        assertEquals("To change the password, provide both current and new password", ex.getMessage());
    }

    @Test
    void shouldThrowIfOnlyNewPasswordProvided() {
        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO(null, null, "newpass");

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userUpdateService.updateUser("user@example.com", dto));

        assertEquals("To change the password, provide both current and new password", ex.getMessage());
    }

    @Test
    void shouldThrowIfNewPasswordTooShort() {
        User user = new User();
        user.setPassword(new BCryptPasswordEncoder().encode("oldpass"));

        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO(null, "oldpass", "123");

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userUpdateService.updateUser("user@example.com", dto));

        assertEquals("The new password must be at least 6 characters long", ex.getMessage());
    }

    @Test
    void shouldThrowIfOldPasswordDoesNotMatch() {
        User user = new User();
        user.setPassword(new BCryptPasswordEncoder().encode("oldpass"));

        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO(null, "wrongpass", "newpassword");

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userUpdateService.updateUser("user@example.com", dto));

        assertEquals("Current password is incorrect", ex.getMessage());
    }

    @Test
    void shouldUpdatePasswordSuccessfully() {
        User user = new User();
        String oldPassword = "oldpass";
        String newPassword = "newpassword";
        user.setPassword(new BCryptPasswordEncoder().encode(oldPassword));

        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO(null, oldPassword, newPassword);

        userUpdateService.updateUser("user@example.com", dto);

        assertNotNull(user.getPassword());
        assertNotEquals(oldPassword, user.getPassword());
        verify(userRepository).save(user);
    }
}
