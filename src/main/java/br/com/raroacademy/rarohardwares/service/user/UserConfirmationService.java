package br.com.raroacademy.rarohardwares.service.user;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;

@Service
public class UserConfirmationService {

    @Autowired
    private UserRepository userRepository;

    public void confirmAccount(String token) {
        User user = userRepository.findByConfirmationToken(token);

        if (user == null) {
            throw new IllegalArgumentException("Invalid activation token");
        }

        if (user.getActive()) {
            throw new IllegalArgumentException("Account is already active");
        }

        if (user.getConfirmationTokenExpiresAt() == null || user.getConfirmationTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Activation token expired");
        }

        user.setActive(true);
        user.setConfirmationToken(null);
        user.setConfirmationTokenExpiresAt(null);
        userRepository.save(user);
    }
}
