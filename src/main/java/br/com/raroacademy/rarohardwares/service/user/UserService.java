package br.com.raroacademy.rarohardwares.service.user;

import br.com.raroacademy.rarohardwares.config.security.JwtUtil;
import br.com.raroacademy.rarohardwares.domain.user.dto.CreateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.dto.UpdateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.email.Email;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
public class UserService {

    @Autowired
     private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public void confirmAccount(String token) {
        log.info("Starting confirmAccount with token: {}", token);

        User user = userRepository.findByConfirmationToken(token);

        if (user == null) {
            log.info("Invalid activation token provided");
            throw new IllegalArgumentException("Invalid activation token");
        }

        if (user.getActive()) {
            log.info("Account is already active for token: {}", token);
            throw new IllegalArgumentException("Account is already active");
        }

        if (user.getConfirmationTokenExpiresAt() == null || user.getConfirmationTokenExpiresAt().isBefore(LocalDateTime.now())) {
            log.info("Activation token expired for token: {}", token);
            throw new IllegalArgumentException("Activation token expired");
        }

        user.setActive(true);
        user.setConfirmationToken(null);
        user.setConfirmationTokenExpiresAt(null);
        userRepository.save(user);
        log.info("Account confirmed successfully for user: {}", user.getEmail());

    }

    public User create(CreateUserRequestDTO dto) {
        log.info("Starting create user with email: {}", dto.email());

        if (!Email.isValid(dto.email())) {
            log.info("Invalid email provided: {}", dto.email());
            throw new IllegalArgumentException("Invalid email");
        }

        if (dto.name() == null || dto.name().isBlank() || dto.name().length() < 3) {
            log.info("Invalid name provided: '{}'", dto.name());
            throw new IllegalArgumentException("Name must be at least 3 characters long");
        }

        if (dto.password() == null || dto.password().length() < 6) {
            log.info("Invalid password length");
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }

        if (userRepository.findByEmail(dto.email()) != null) {
            log.info("User with email {} already exists", dto.email());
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

        log.info("User created successfully: {}", createdUser.getEmail());
        return createdUser;
    }

    public String login(String email, String password) {
        log.info("Starting login for email: {}", email);

        if (!Email.isValid(email)) {
            log.info("Invalid email provided for login: {}", email);
            throw new IllegalArgumentException("Invalid email");
        }

        User user = userRepository.findByEmail(email);

        if (user == null) {
            log.info("User not found for email: {}", email);
            throw new IllegalArgumentException("User not found");
        }

        if (!user.getActive()) {
            log.info("Account not activated for email: {}", email);
            throw new IllegalArgumentException("Account has not been activated");
        }

        if (!new BCryptPasswordEncoder().matches(password, user.getPassword())) {
            log.info("Invalid password attempt for email: {}", email);
            throw new IllegalArgumentException("Invalid password");
        }

        String token = JwtUtil.generateToken(user.getEmail());
        log.info("Login successful for email: {}", email);
        return token;    }

    public void sendEmailRecovery(String email) {
        log.info("Starting sendEmailRecovery for email: {}", email);

        if (!Email.isValid(email)) {
            log.info("Invalid email provided for password recovery: {}", email);
            throw new IllegalArgumentException("Invalid email");
        }

        User user = userRepository.findByEmail(email);
        if (user == null) {
            log.info("User not found for password recovery: {}", email);
            throw new IllegalArgumentException("User not found");
        }

        String token = UUID.randomUUID().toString();
        user.setResetPasswordToken(token);
        user.setResetPasswordExpiresAt(LocalDateTime.now().plusHours(2));
        userRepository.save(user);

        emailService.sendRecoveryPasswordEmail(user, token);
        log.info("Password recovery email sent for user: {}", email);
    }

    public void resetPassword(String token, String newPassword) {
        log.info("Starting resetPassword with token: {}", token);

        User user = userRepository.findByResetPasswordToken(token);

        if (user == null
                || user.getResetPasswordExpiresAt() == null
                || user.getResetPasswordExpiresAt().isBefore(LocalDateTime.now())) {
            log.info("Invalid or expired reset token: {}", token);
            throw new IllegalArgumentException("Invalid or expired token");
        }

        if (newPassword == null || newPassword.length() < 6) {
            log.info("New password does not meet length requirements");
            throw new IllegalArgumentException("New password must be at least 6 characters long");
        }

        var encryptedPassword = new BCryptPasswordEncoder().encode(newPassword);
        user.setPassword(encryptedPassword);
        user.setResetPasswordToken(null);
        user.setResetPasswordExpiresAt(null);
        userRepository.save(user);

        log.info("Password reset successfully for user: {}", user.getEmail());
    }

    public void updateUser(String email, UpdateUserRequestDTO dto) {
        log.info("Starting updateUser for email: {}", email);

        User user = userRepository.findByEmail(email);
        if (user == null) {
            log.info("User not found for update: {}", email);
            throw new IllegalArgumentException("User not found");
        }

        if (dto.name() != null && !dto.name().isBlank() && dto.name().length() >= 3) {
            log.info("User name updated for email: {}", email);
            user.setName(dto.name());
        }

        boolean oldPasswordProvided = dto.oldPassword() != null && !dto.oldPassword().isBlank();
        boolean newPasswordProvided = dto.newPassword() != null && !dto.newPassword().isBlank();

        if (oldPasswordProvided ^ newPasswordProvided) {
            log.info("Password change attempt with incomplete info for user: {}", email);
            throw new IllegalArgumentException("To change the password, provide both current and new password");
        }

        if (oldPasswordProvided && newPasswordProvided) {
            if (dto.newPassword().length() < 6) {
                log.info("New password too short for user: {}", email);
                throw new IllegalArgumentException("The new password must be at least 6 characters long");
            }

            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            if (!encoder.matches(dto.oldPassword(), user.getPassword())) {
                log.info("Incorrect current password for user: {}", email);
                throw new IllegalArgumentException("Current password is incorrect");
            }

            user.setPassword(encoder.encode(dto.newPassword()));
            log.info("User password updated for email: {}", email);
        }

        userRepository.save(user);
        log.info("User update completed for email: {}", email);
    }
}
