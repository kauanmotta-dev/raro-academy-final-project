package br.com.raroacademy.rarohardwares.service.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.raroacademy.rarohardwares.domain.user.email.Email;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.config.scheduler.security.JwtUtil;

@Service
public class UserLoginService {

    @Autowired
    private UserRepository userRepository;

    public String login(String email, String password) {
        if (!Email.isValid(email)) {
            throw new IllegalArgumentException("Invalid email");
        }

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (!user.getActive()) {
            throw new IllegalArgumentException("Account has not been activated");
        }

        if (!new BCryptPasswordEncoder().matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

        return JwtUtil.generateToken(user.getEmail());
    }
}
