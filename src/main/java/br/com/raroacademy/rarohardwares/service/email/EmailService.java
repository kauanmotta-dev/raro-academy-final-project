package br.com.raroacademy.rarohardwares.service.email;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(String recipient, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(body);
        message.setFrom("youremail@gmail.com");
        mailSender.send(message);
    }

    public void sendRecoveryPasswordEmail(User user, String token) {
        String link = "https://system.com.br/user/reset-password?token=" + token;
        String subject = "Password recovery";
        String body = """
                Hello,
                
                We received your password reset request.
                Click the link below to reset your password. The link is valid for 2 hours:
                
                """
                + link + "\n\nIf you did not request it, please ignore this email.";

        sendEmail(user.getEmail(), subject, body);
    }

    public void sendConfirmationEmail(User user) {
        String link = "https://system.com.br/user/activate?token=" + user.getConfirmationToken();
        String subject = "Account activation";
        String body = "Hello " + user.getName() + ",\n\n"
                + "Thank you for registering! Please activate your account by clicking the link below:\n\n"
                + link + "\n\nIf you have not registered, please ignore this email.";

        sendEmail(user.getEmail(), subject, body);
    }
}
