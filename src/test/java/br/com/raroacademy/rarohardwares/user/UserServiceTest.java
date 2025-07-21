package br.com.raroacademy.rarohardwares.user;

import java.time.LocalDateTime;

import br.com.raroacademy.rarohardwares.config.security.JwtUtil;
import br.com.raroacademy.rarohardwares.domain.user.dto.CreateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.dto.UpdateUserRequestDTO;
import br.com.raroacademy.rarohardwares.exception.email.EmailAlreadyExistsException;
import br.com.raroacademy.rarohardwares.exception.user.UserIsAlreadyActiveException;
import br.com.raroacademy.rarohardwares.exception.user.UserIsNotActiveException;
import br.com.raroacademy.rarohardwares.exception.user.UserNotFoundException;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import br.com.raroacademy.rarohardwares.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;



@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @Spy
    private BCryptPasswordEncoder passwordEncoder;

    @Captor
    private ArgumentCaptor<User> userCaptor;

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

            UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {
                userService.confirmAccount(TOKEN);
            });

            assertEquals("Invalid activation token", exception.getMessage());
        }

        @Test
        void confirmAccount_shouldThrow_whenUserAlreadyActive() {
            user.setActive(true);
            when(userRepository.findByConfirmationToken(TOKEN)).thenReturn(user);

            UserIsAlreadyActiveException exception = assertThrows(UserIsAlreadyActiveException.class, () -> {
                userService.confirmAccount(TOKEN);
            });

            assertEquals("Account is already active", exception.getMessage());
        }

        @Test
        void confirmAccount_shouldThrow_whenTokenExpired() {
            user.setConfirmationTokenExpiresAt(LocalDateTime.now().minusMinutes(1));
            when(userRepository.findByConfirmationToken(TOKEN)).thenReturn(user);

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                userService.confirmAccount(TOKEN);
            });

            assertEquals("Activation token expired", exception.getMessage());
        }

        @Test
        void confirmAccount_shouldActivateUser_whenValidToken() {
            when(userRepository.findByConfirmationToken(TOKEN)).thenReturn(user);

            userService.confirmAccount(TOKEN);

            assertTrue(user.getActive());
            assertNull(user.getConfirmationToken());
            assertNull(user.getConfirmationTokenExpiresAt());

            verify(userRepository, times(1)).save(user);
        }

    @Test
    void shouldCreateUserSuccessfully() {
        // Arrange
        var dto = new CreateUserRequestDTO("John Doe", "john@example.com", "123456");

        when(userRepository.findByEmail(dto.email())).thenReturn(null);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User createdUser = userService.create(dto);

        // Assert
        assertNotNull(createdUser);
        assertEquals(dto.name(), createdUser.getName());
        assertEquals(dto.email(), createdUser.getEmail());
        assertFalse(createdUser.getActive());
        assertNotNull(createdUser.getConfirmationToken());
        assertNotNull(createdUser.getConfirmationTokenExpiresAt());

        verify(emailService, times(1)).sendConfirmationEmail(createdUser);
    }

    @Test
    void shouldThrowIfEmailInvalidLogin() {
        var dto = new CreateUserRequestDTO("John", "invalid-email", "123456");

        var exception = assertThrows(IllegalArgumentException.class, () -> userService.create(dto));
        assertEquals("Invalid email", exception.getMessage());
    }

    @Test
    void shouldThrowIfNameIsNullOrTooShort() {
        var dto1 = new CreateUserRequestDTO(null, "john@example.com", "123456");
        var dto2 = new CreateUserRequestDTO("Jo", "john@example.com", "123456");
        var dto3 = new CreateUserRequestDTO(" ", "john@example.com", "123456");

        assertThrows(IllegalArgumentException.class, () -> userService.create(dto1));
        assertThrows(IllegalArgumentException.class, () -> userService.create(dto2));
        assertThrows(IllegalArgumentException.class, () -> userService.create(dto3));
    }

    @Test
    void shouldThrowIfPasswordInvalidLogin() {
        var dto1 = new CreateUserRequestDTO("John", "john@example.com", null);
        var dto2 = new CreateUserRequestDTO("John", "john@example.com", "123");

        assertThrows(IllegalArgumentException.class, () -> userService.create(dto1));
        assertThrows(IllegalArgumentException.class, () -> userService.create(dto2));
    }

    @Test
    void shouldThrowIfUserAlreadyExists() {
        var dto = new CreateUserRequestDTO("John", "john@example.com", "123456");
        when(userRepository.findByEmail(dto.email())).thenReturn(new User());

        EmailAlreadyExistsException exception = assertThrows(EmailAlreadyExistsException.class, () -> userService.create(dto));
        assertEquals("User with this email already exists", exception.getMessage());
    }

    @Test
    void shouldThrowIfEmailInvalid() {
        String invalidEmail = "invalid-email";

        var exception = assertThrows(IllegalArgumentException.class,
                () -> userService.login(invalidEmail, "password"));

        assertEquals("Invalid email", exception.getMessage());
    }
    //

    @Test
    void shouldThrowIfUserNotFound2() {
        String email = "user@example.com";

        when(userRepository.findByEmail(email)).thenReturn(null);

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> userService.login(email, "password"));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void shouldThrowIfAccountNotActivated() {
        String email = "john@example.com";
        User user = new User();
        user.setEmail(email);
        user.setActive(false);

        when(userRepository.findByEmail(email)).thenReturn(user);

        UserIsNotActiveException exception = assertThrows(UserIsNotActiveException.class,
                () -> userService.login(email, "password"));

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
                () -> userService.login(email, "wrongPassword"));

        assertEquals("Invalid password", exception.getMessage());
    }

    @Test
    void shouldThrowIfEmailIsInvalid() {
        String invalidEmail = "invalid";

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userService.sendEmailRecovery(invalidEmail));

        assertEquals("Invalid email", ex.getMessage());
    }

    @Test
    void shouldThrowIfUserNotFound() {
        String email = "user@example.com";
        when(userRepository.findByEmail(email)).thenReturn(null);

        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> userService.sendEmailRecovery(email));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void shouldSendRecoveryEmailSuccessfully() {
        String email = "user@example.com";
        User user = new User();
        user.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(user);
        when(userRepository.save(any())).thenReturn(user);

        userService.sendEmailRecovery(email);

        verify(userRepository).save(user);
        verify(emailService).sendRecoveryPasswordEmail(eq(user), anyString());

        assertNotNull(user.getResetPasswordToken());
        assertNotNull(user.getResetPasswordExpiresAt());
    }

    @Test
    void shouldThrowIfTokenIsInvalid() {
        String token = "invalid";
        when(userRepository.findByResetPasswordToken(token)).thenReturn(null);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userService.resetPassword(token, "newPassword"));

        assertEquals("Invalid or expired token", ex.getMessage());
    }

    @Test
    void shouldThrowIfTokenIsExpired() {
        String token = "valid";
        User user = new User();
        user.setResetPasswordExpiresAt(LocalDateTime.now().minusMinutes(1));
        when(userRepository.findByResetPasswordToken(token)).thenReturn(user);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userService.resetPassword(token, "newPassword"));

        assertEquals("Invalid or expired token", ex.getMessage());
    }

    @Test
    void shouldThrowIfNewPasswordIsTooShort() {
        String token = "valid";
        User user = new User();
        user.setResetPasswordExpiresAt(LocalDateTime.now().plusHours(1));
        when(userRepository.findByResetPasswordToken(token)).thenReturn(user);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userService.resetPassword(token, "123"));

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

        userService.resetPassword(token, newPassword);

        assertNotNull(user.getPassword());
        assertNull(user.getResetPasswordToken());
        assertNull(user.getResetPasswordExpiresAt());

        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowIfUserNotFoundUpdate() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(null);

        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> userService.updateUser("notfound@example.com", mock(UpdateUserRequestDTO.class)));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void shouldUpdateNameIfValid() {
        User user = new User();
        user.setName("Old Name");

        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO("New Name", null, null);

        userService.updateUser("user@example.com", dto);

        assertEquals("New Name", user.getName());
        verify(userRepository).save(user);
    }

    @Test
    void shouldNotUpdateNameIfTooShort() {
        User user = new User();
        user.setName("Old Name");

        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO("ab", null, null);

        userService.updateUser("user@example.com", dto);

        assertEquals("Old Name", user.getName());
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowIfOnlyOldPasswordProvided() {
        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO(null, "oldpass", null);

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser("user@example.com", dto));

        assertEquals("To change the password, provide both current and new password", ex.getMessage());
    }

    @Test
    void shouldThrowIfOnlyNewPasswordProvided() {
        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO(null, null, "newpass");

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser("user@example.com", dto));

        assertEquals("To change the password, provide both current and new password", ex.getMessage());
    }

    @Test
    void shouldThrowIfNewPasswordTooShort() {
        User user = new User();
        user.setPassword(new BCryptPasswordEncoder().encode("oldpass"));

        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO(null, "oldpass", "123");

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser("user@example.com", dto));

        assertEquals("The new password must be at least 6 characters long", ex.getMessage());
    }

    @Test
    void shouldThrowIfOldPasswordDoesNotMatch() {
        User user = new User();
        user.setPassword(new BCryptPasswordEncoder().encode("oldpass"));

        when(userRepository.findByEmail("user@example.com")).thenReturn(user);

        UpdateUserRequestDTO dto = new UpdateUserRequestDTO(null, "wrongpass", "newpassword");

        var ex = assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser("user@example.com", dto));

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

        userService.updateUser("user@example.com", dto);

        assertNotNull(user.getPassword());
        assertNotEquals(oldPassword, user.getPassword());
        verify(userRepository).save(user);
    }


    @Test
    void login_shouldReturnToken_whenCredentialsAreCorrect() {
        String email = "test@example.com";
        String password = "123456";
        String encodedPassword = new BCryptPasswordEncoder().encode(password);

        User mockUser = new User();
        mockUser.setEmail(email);
        mockUser.setPassword(encodedPassword);
        mockUser.setActive(true);

        Mockito.when(userRepository.findByEmail(email)).thenReturn(mockUser);

        try (MockedStatic<JwtUtil> jwtUtilMock = Mockito.mockStatic(JwtUtil.class)) {
            jwtUtilMock.when(() -> JwtUtil.generateToken(email)).thenReturn("mocked.jwt.token");

            String result = userService.login(email, password);

            assertNotNull(result);
            assertEquals("mocked.jwt.token", result);
        }
    }
}


