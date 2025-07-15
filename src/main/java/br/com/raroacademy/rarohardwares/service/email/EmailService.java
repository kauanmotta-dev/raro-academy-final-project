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
        message.setFrom("seuemail@gmail.com");
        mailSender.send(message);
    }

    public void sendRecoveryPasswordEmail(User user, String token) {
        String link = "https://sistema.com.br/usuario/resetar-senha?token=" + token;
        String subject = "Recuperação de senha";
        String body = """
                      Ol\u00e1,
                      
                      Recebemos sua solicita\u00e7\u00e3o de redefini\u00e7\u00e3o de senha.
                      Clique no link abaixo para redefinir sua senha. O link \u00e9 v\u00e1lido por 2 horas:
                      
                      """
                + link + "\n\nSe você não solicitou, ignore este email.";

        sendEmail(user.getEmail(), subject, body);
    }

    public void sendConfirmationEmail(User user) {
        String link = "https://sistema.com.br/usuario/ativar?token=" + user.getConfirmationToken();
        String subject = "Ativação de conta";
        String body = "Olá " + user.getName() + ",\n\n"
                + "Obrigado por se registrar! Por favor, ative sua conta clicando no link abaixo:\n\n"
                + link + "\n\nSe você não se registrou, ignore este email.";

        sendEmail(user.getEmail(), subject, body);
    }
}
