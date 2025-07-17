package br.com.raroacademy.rarohardwares.service.email;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final String FROM_EMAIL = "seuemail@gmail.com";
    private static final String RECOVERY_SUBJECT = "Password Recovery";
    private static final String RECOVERY_BODY_TEMPLATE = """
            Hello,
            
            We received your password reset request.
            Click the link below to reset your password. The link is valid for 2 hours:
            
            %s
            
            If you did not request this, please ignore this email.
            """;

    private static final String CONFIRMATION_SUBJECT = "Account Activation";
    private static final String CONFIRMATION_BODY_TEMPLATE = """
            Hello %s,
            
            Thank you for registering! Please activate your account by clicking the link below:
            
            %s
            
            If you did not register, please ignore this email.
            """;

    private static final String LOW_STOCK_SUBJECT = "Low Stock";
    private static final String LOW_STOCK_BODY = """
            WARNING,
             Please restock as soon as possible.
            """;

    private static final String RECOVERY_URL = "http://127.0.0.1:8081/user/reset-password?resetToken=";
    private static final String CONFIRMATION_URL = "http://127.0.0.1:8081/user/confirm?token=";

    private final JavaMailSender mailSender;

    private void sendEmail(final String recipient, final String subject, final String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(body);
        message.setFrom(FROM_EMAIL);
        mailSender.send(message);
    }

    public void sendRecoveryPasswordEmail(final User user, final String token) {
        String link = RECOVERY_URL + token;
        String body = String.format(RECOVERY_BODY_TEMPLATE, link);
        sendEmail(user.getEmail(), RECOVERY_SUBJECT, body);
    }

    public void sendConfirmationEmail(final User user) {
        String link = CONFIRMATION_URL + user.getConfirmationToken();
        String body = String.format(CONFIRMATION_BODY_TEMPLATE, user.getName(), link);
        sendEmail(user.getEmail(), CONFIRMATION_SUBJECT, body);
    }

    public void notifyNeedForReplenishment(String userEmail) {
        sendEmail(userEmail, LOW_STOCK_SUBJECT, LOW_STOCK_BODY);
    }
}