package br.com.raroacademy.service.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

import br.com.raroacademy.rarohardwares.controller.user.dto.CreateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import br.com.raroacademy.rarohardwares.service.user.UserCreationService;

class UserCreationServiceTest {

    @InjectMocks
    private UserCreationService userCreationService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldCreateUserSuccessfully() {
        // Arrange
        var dto = new CreateUserRequestDTO("John Doe", "john@example.com", "123456");

        when(userRepository.findByEmail(dto.email())).thenReturn(null);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User createdUser = userCreationService.create(dto);

        // Assert
        assertNotNull(createdUser);
        assertEquals(dto.name(), createdUser.getName());
        assertEquals(dto.email(), createdUser.getEmail());
        assertFalse(createdUser.getActive());
        assertNotNull(createdUser.getConfirmationToken());
        assertNotNull(createdUser.getConfirmationTokenExpiresAt());

        // Verifica se o e-mail foi enviado
        verify(emailService, times(1)).sendConfirmationEmail(createdUser);
    }

    @Test
    void shouldThrowIfEmailInvalid() {
        var dto = new CreateUserRequestDTO("John", "invalid-email", "123456");

        var exception = assertThrows(IllegalArgumentException.class, () -> userCreationService.create(dto));
        assertEquals("Invalid email", exception.getMessage());
    }

    @Test
    void shouldThrowIfNameIsNullOrTooShort() {
        var dto1 = new CreateUserRequestDTO(null, "john@example.com", "123456");
        var dto2 = new CreateUserRequestDTO("Jo", "john@example.com", "123456");
        var dto3 = new CreateUserRequestDTO(" ", "john@example.com", "123456");

        assertThrows(IllegalArgumentException.class, () -> userCreationService.create(dto1));
        assertThrows(IllegalArgumentException.class, () -> userCreationService.create(dto2));
        assertThrows(IllegalArgumentException.class, () -> userCreationService.create(dto3));
    }

    @Test
    void shouldThrowIfPasswordInvalid() {
        var dto1 = new CreateUserRequestDTO("John", "john@example.com", null);
        var dto2 = new CreateUserRequestDTO("John", "john@example.com", "123");

        assertThrows(IllegalArgumentException.class, () -> userCreationService.create(dto1));
        assertThrows(IllegalArgumentException.class, () -> userCreationService.create(dto2));
    }

    @Test
    void shouldThrowIfUserAlreadyExists() {
        var dto = new CreateUserRequestDTO("John", "john@example.com", "123456");
        when(userRepository.findByEmail(dto.email())).thenReturn(new User());

        var exception = assertThrows(IllegalArgumentException.class, () -> userCreationService.create(dto));
        assertEquals("User with this email already exists", exception.getMessage());
    }
}
