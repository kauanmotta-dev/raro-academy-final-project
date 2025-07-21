package br.com.raroacademy.rarohardwares.service.user;

import br.com.raroacademy.rarohardwares.config.security.JwtUtil;
import br.com.raroacademy.rarohardwares.domain.user.dto.CreateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.dto.UpdateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.email.Email;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.exceptions.email.EmailAlreadyExistsException;
import br.com.raroacademy.rarohardwares.exceptions.email.EmailInvalidException;
import br.com.raroacademy.rarohardwares.exceptions.email.TokenInvalidException;
import br.com.raroacademy.rarohardwares.exceptions.user.UserIsNotActiveException;
import br.com.raroacademy.rarohardwares.exceptions.user.UserNameException;
import br.com.raroacademy.rarohardwares.exceptions.user.UserNotFoundException;
import br.com.raroacademy.rarohardwares.exceptions.user.UserPasswordException;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
     private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public void confirmAccount(String token) {
        User user = userRepository.findByConfirmationToken(token);

        if (user == null) {
            throw new UserNotFoundException("Invalid activation token");
        }

        if (user.getActive()) {
            throw new UserIsAlreadyActiveException("Account is already active");
        }

        if (user.getConfirmationTokenExpiresAt() == null || user.getConfirmationTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenInvalidException("Activation token expired");
        }

        user.setActive(true);
        user.setConfirmationToken(null);
        user.setConfirmationTokenExpiresAt(null);
        userRepository.save(user);
    }

    public User create(CreateUserRequestDTO dto) {
        if (!Email.isValid(dto.email())) {
            throw new EmailInvalidException("Invalid email");
        }

        if (dto.name() == null || dto.name().isBlank() || dto.name().length() < 3) {
            throw new UserNameException("Name must be at least 3 characters long");
        }

        if (dto.password() == null || dto.password().length() < 6) {
            throw new UserPasswordException("Password must be at least 6 characters long");
        }

        if (userRepository.findByEmail(dto.email()) != null) {
            throw new EmailAlreadyExistsException("User with this email already exists");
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

    public String login(String email, String password) {
        if (!Email.isValid(email)) {
            throw new EmailInvalidException("Invalid email");
        }

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new UserNotFoundException("User not found");
        }

        if (!user.getActive()) {
            throw new UserIsNotActiveException("Account has not been activated");
        }

        if (!new BCryptPasswordEncoder().matches(password, user.getPassword())) {
            throw new UserPasswordException("Invalid password");
        }

        return JwtUtil.generateToken(user.getEmail());
    }

    public void sendEmailRecovery(String email) {
        if (!Email.isValid(email)) {
            throw new EmailInvalidException("Invalid email");
        }

        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }

        String token = UUID.randomUUID().toString();
        user.setResetPasswordToken(token);
        user.setResetPasswordExpiresAt(LocalDateTime.now().plusHours(2));
        userRepository.save(user);

        emailService.sendRecoveryPasswordEmail(user, token);
    }

    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetPasswordToken(token);

        if (user == null
                || user.getResetPasswordExpiresAt() == null
                || user.getResetPasswordExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenInvalidException("Invalid or expired token");
        }

        if (newPassword == null || newPassword.length() < 6) {
            throw new UserPasswordException("New password must be at least 6 characters long");
        }

        var encryptedPassword = new BCryptPasswordEncoder().encode(newPassword);
        user.setPassword(encryptedPassword);
        user.setResetPasswordToken(null);
        user.setResetPasswordExpiresAt(null);
        userRepository.save(user);
    }

    public void updateUser(String email, UpdateUserRequestDTO dto) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }

        if (dto.name() != null && !dto.name().isBlank() && dto.name().length() >= 3) {
            user.setName(dto.name());
        }

        boolean oldPasswordProvided = dto.oldPassword() != null && !dto.oldPassword().isBlank();
        boolean newPasswordProvided = dto.newPassword() != null && !dto.newPassword().isBlank();

        if (oldPasswordProvided ^ newPasswordProvided) {
            throw new UserPasswordException("To change the password, provide both current and new password");
        }

        if (oldPasswordProvided && newPasswordProvided) {
            if (dto.newPassword().length() < 6) {
                throw new UserPasswordException("The new password must be at least 6 characters long");
            }

            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            if (!encoder.matches(dto.oldPassword(), user.getPassword())) {
                throw new UserPasswordException("Current password is incorrect");
            }

            user.setPassword(encoder.encode(dto.newPassword()));
        }

        userRepository.save(user);
    }
}
