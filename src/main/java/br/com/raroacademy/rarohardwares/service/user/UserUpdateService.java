package br.com.raroacademy.rarohardwares.service.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.raroacademy.rarohardwares.controller.user.dto.UpdateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;

@Service
public class UserUpdateService {

    @Autowired
    private UserRepository userRepository;

    public void updateUser(String email, UpdateUserRequestDTO dto) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (dto.name() != null && !dto.name().isBlank() && dto.name().length() >= 3) {
            user.setName(dto.name());
        }

        boolean oldPasswordProvided = dto.oldPassword() != null && !dto.oldPassword().isBlank();
        boolean newPasswordProvided = dto.newPassword() != null && !dto.newPassword().isBlank();

        if (oldPasswordProvided ^ newPasswordProvided) {
            throw new IllegalArgumentException("To change the password, provide both current and new password");
        }

        if (oldPasswordProvided && newPasswordProvided) {
            if (dto.newPassword().length() < 6) {
                throw new IllegalArgumentException("The new password must be at least 6 characters long");
            }

            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            if (!encoder.matches(dto.oldPassword(), user.getPassword())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }

            user.setPassword(encoder.encode(dto.newPassword()));
        }

        userRepository.save(user);
    }
}
