package br.com.raroacademy.rarohardwares.service.user;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.raroacademy.rarohardwares.controller.user.dto.CreateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.email.Email;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.email.EmailService;

@Service
public class UserCreationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public User create(CreateUserRequestDTO dto) {
        if (!Email.isValid(dto.email())) {
            throw new IllegalArgumentException("Invalid email");
        }

        if (dto.name() == null || dto.name().isBlank() || dto.name().length() < 3) {
            throw new IllegalArgumentException("Name must be at least 3 characters long");
        }

        if (dto.password() == null || dto.password().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }

        if (userRepository.findByEmail(dto.email()) != null) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        var encryptedPassword = new BCryptPasswordEncoder().encode(dto.password());

        User user = new User();
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setPassword(encryptedPassword);
        user.setActive(false);
        user.setConfirmationToken(UUID.randomUUID().toString());
        user.setConfirmationTokenExpiresAt(LocalDateTime.now().plusHours(24));

        var createdUser = userRepository.save(user);

        if (createdUser != null) {
            emailService.sendConfirmationEmail(createdUser);
        }

        return createdUser;
    }
}
