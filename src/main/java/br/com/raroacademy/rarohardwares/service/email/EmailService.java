package br.com.raroacademy.rarohardwares.service.email;

import org.springframework.stereotype.Service;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;

@Service
public class EmailService {

    public void sendEmail(String recipient, String subject, String body) {
        System.out.println("Enviando email para: " + recipient);
        System.out.println("Assunto: " + subject);
        System.out.println("Corpo: " + body);
    }

    public void sendEmailRecoveryPassword(User user, String token) {
        String link = "https://sistema.com.br/usuario/resetar-senha?token=" + token;
        String subject = "Recuperação de senha";
        String body = "Olá,\n\nRecebemos sua solicitação de redefinição de senha.\n"
                + "Clique no link abaixo para redefinir sua senha. O link é válido por 2 horas:\n\n"
                + link + "\n\nSe você não solicitou, ignore este email.";

        sendEmail(user.getEmail(), subject, body);
    }
}
