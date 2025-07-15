package br.com.raroacademy.rarohardwares.controller.user;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.rarohardwares.controller.dto.MessageResponseDTO;
import br.com.raroacademy.rarohardwares.controller.user.dto.CreateUserRequestDTO;
import br.com.raroacademy.rarohardwares.controller.user.dto.ForgotPasswordRequestDTO;
import br.com.raroacademy.rarohardwares.controller.user.dto.LoginRequestDTO;
import br.com.raroacademy.rarohardwares.controller.user.dto.LoginResponseDTO;
import br.com.raroacademy.rarohardwares.controller.user.dto.ResetPasswordRequestDTO;
import br.com.raroacademy.rarohardwares.controller.user.dto.UpdateUserRequestDTO;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;
import br.com.raroacademy.rarohardwares.service.user.UserConfirmationService;
import br.com.raroacademy.rarohardwares.service.user.UserCreationService;
import br.com.raroacademy.rarohardwares.service.user.UserLoginService;
import br.com.raroacademy.rarohardwares.service.user.UserRecoveryService;
import br.com.raroacademy.rarohardwares.service.user.UserUpdateService;

@RestController
@RequestMapping("user")
public class UserController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserLoginService userLoginService;

    @Autowired
    UserCreationService userCreationService;

    @Autowired
    UserRecoveryService userRecoveryService;

    @Autowired
    UserConfirmationService userConfirmationService;

    @Autowired
    UserUpdateService userUpdateService;

    @GetMapping
    public List<User> listAll() {
        return userRepository.findAll();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequest) {
        String accessToken = userLoginService.login(loginRequest.email(), loginRequest.password());
        return ResponseEntity.ok(new LoginResponseDTO(accessToken));
    }

    @PostMapping("/create")
    public ResponseEntity<MessageResponseDTO> register(@RequestBody CreateUserRequestDTO dto) {
        userCreationService.create(dto);
        return ResponseEntity.ok(new MessageResponseDTO("Account successfully created, check your email to activate it"));
    }

    @PostMapping("/confirm")
    public ResponseEntity<MessageResponseDTO> activate(@RequestParam String token) {
        userConfirmationService.confirmAccount(token);
        return ResponseEntity.ok(new MessageResponseDTO("Account successfully activated"));
    }

    @PutMapping("/update")
    public ResponseEntity<MessageResponseDTO> updateUser(@RequestBody UpdateUserRequestDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        userUpdateService.updateUser(email, dto);
        return ResponseEntity.ok(new MessageResponseDTO("Data successfully updated"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponseDTO> forgotPassword(@RequestBody ForgotPasswordRequestDTO dto) {
        userRecoveryService.sendEmailRecovery(dto.email());
        return ResponseEntity.ok(new MessageResponseDTO("If the email exists, we will send recovery instructions"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponseDTO> resetPassword(@RequestBody ResetPasswordRequestDTO dto) {
        userRecoveryService.resetPassword(dto.resetToken(), dto.newPassword());
        return ResponseEntity.ok().body(new MessageResponseDTO("Password successfully reset"));
    }
}
