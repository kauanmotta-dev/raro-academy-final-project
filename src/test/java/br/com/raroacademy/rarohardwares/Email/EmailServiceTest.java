package br.com.raroacademy.rarohardwares.Email;

import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryManagerResponseDTO;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;

import java.util.List;

import static org.mockito.Mockito.*;

class EmailServiceTest {

    @InjectMocks
    private EmailService emailService;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private UserRepository userRepository;

    @Captor
    private ArgumentCaptor<SimpleMailMessage> mailMessageCaptor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldSendRecoveryPasswordEmail() {
        User user = new User();
        user.setEmail("test@example.com");
        String token = "123456";

        emailService.sendRecoveryPasswordEmail(user, token);

        verify(mailSender).send(mailMessageCaptor.capture());
        SimpleMailMessage message = mailMessageCaptor.getValue();

        assert message.getTo()[0].equals("test@example.com");
        assert message.getSubject().equals("Password Recovery");
        assert message.getText().contains(token);
    }

    @Test
    void shouldSendConfirmationEmail() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setName("Stefany");
        user.setConfirmationToken("abc123");

        emailService.sendConfirmationEmail(user);

        verify(mailSender).send(mailMessageCaptor.capture());
        SimpleMailMessage message = mailMessageCaptor.getValue();

        assert message.getTo()[0].equals("user@example.com");
        assert message.getSubject().equals("Account Activation");
        assert message.getText().contains("abc123");
        assert message.getText().contains("Stefany");
    }

    @Test
    void shouldNotifyNeedForReplenishment() {
        InventoryManagerResponseDTO item = new InventoryManagerResponseDTO(1L, "Monitor", 2, 10);
        User user1 = new User(); user1.setEmail("a@example.com");
        User user2 = new User(); user2.setEmail("b@example.com");

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        emailService.notifyNeedForReplenishment(List.of(item));

        verify(mailSender, times(2)).send(mailMessageCaptor.capture());
        List<SimpleMailMessage> messages = mailMessageCaptor.getAllValues();

        for (SimpleMailMessage msg : messages) {
            assert msg.getSubject().equals("LOW STOCK");
            assert msg.getText().contains("Monitor");
        }
    }
}
