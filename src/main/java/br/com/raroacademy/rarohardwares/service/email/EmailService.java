package br.com.raroacademy.rarohardwares.service.email;

import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryManagerResponseDTO;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final UserRepository userRepository;

    private static final String FROM_EMAIL = "seuemail@gmail.com";
    private static final String RECOVERY_SUBJECT = "Password Recovery";
    private static final String RECOVERY_BODY_TEMPLATE = """
            Hello,
            
            We received your password reset request.
            Use the Token below to reset your password, The token is valid for 2 hours.
            
            %s
            
            
            If you did not request this, please ignore this email.
            """;

    private static final String CONFIRMATION_SUBJECT = "Account Activation";
    private static final String CONFIRMATION_BODY_TEMPLATE = """
            Hello %s,
            
            Thank you for registering! Please activate your account with the token below:
            
            %s
            
            If you did not register, please ignore this email.
            """;

    private static final String LOW_STOCK_SUBJECT = "LOW STOCK";
    private static final String LOW_STOCK_BODY = """
            WARNING,
            The following items are below the minimum stock level:
            
            %s
            
            Please restock as soon as possible.
            """;


    private final JavaMailSender mailSender;

    private void sendEmail(final String recipient, final String subject, final String body) {
        log.info("Preparing to send email to '{}' with subject '{}'", recipient, subject);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(body);
        message.setFrom(FROM_EMAIL);
        mailSender.send(message);
        log.info("Email sent to '{}' with subject '{}'", recipient, subject);
    }

    public void sendRecoveryPasswordEmail(final User user, final String token) {
        log.info("Sending password recovery email to user: {}", user.getEmail());
        String body = String.format(RECOVERY_BODY_TEMPLATE, token);
        sendEmail(user.getEmail(), RECOVERY_SUBJECT, body);
        log.info("Password recovery email sent to user: {}", user.getEmail());
    }

    public void sendConfirmationEmail(final User user) {
        log.info("Sending account confirmation email to user: {}", user.getEmail());
        String body = String.format(CONFIRMATION_BODY_TEMPLATE, user.getName(), user.getConfirmationToken());
        sendEmail(user.getEmail(), CONFIRMATION_SUBJECT, body);
        log.info("Account confirmation email sent to user: {}", user.getEmail());
    }

    public void notifyNeedForReplenishment(List<InventoryManagerResponseDTO> lowStockItems) {
        log.info("Notifying users about low stock items: {} items to notify", lowStockItems.size());
        StringBuilder bodyBuilder = new StringBuilder();
        List<User> usersEmail =userRepository.findAll();

        for (InventoryManagerResponseDTO item : lowStockItems) {
            bodyBuilder.append(String.format(
                    "- %s (ID: %d): Available = %d | Need to buy = %d\n",
                    item.name(), item.typeId(), item.availableAmount(), item.amountToBuy()
            ));
        }
        String body = String.format(LOW_STOCK_BODY, bodyBuilder);
        usersEmail.stream()
                .map(User::getEmail)
                .forEach(email -> {
                    log.info("Sending low stock notification email to '{}'", email);

                    sendEmail(email, LOW_STOCK_SUBJECT, body);
                });
        log.info("Finished sending low stock notification emails");
    }
}