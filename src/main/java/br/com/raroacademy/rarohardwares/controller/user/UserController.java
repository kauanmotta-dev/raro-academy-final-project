package br.com.raroacademy.rarohardwares.controller.user;

import java.util.List;

import br.com.raroacademy.rarohardwares.security.SecurityConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name="user", description = "controller to create, save and edit user data")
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
    @Operation( summary = "user login", description = "method for user login and validate")
    @ApiResponse(responseCode = "200", description = "user logged")
    @ApiResponse(responseCode = "400", description = "email not registered")
    @ApiResponse(responseCode = "500", description = "server error")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequest) {
        String accessToken = userLoginService.login(loginRequest.email(), loginRequest.password());
        return ResponseEntity.ok(new LoginResponseDTO(accessToken));
    }

    @PostMapping("/create")
    @Operation( summary = "create user", description = "method for create user")
    @ApiResponse(responseCode = "201", description = "Account successfully created, check your email to activate it")
    @ApiResponse(responseCode = "400", description = "User with this email already exists")
    @ApiResponse(responseCode = "500", description = "Server error")
    public ResponseEntity<MessageResponseDTO> register(@RequestBody CreateUserRequestDTO dto) {
        userCreationService.create(dto);
        return ResponseEntity.ok(new MessageResponseDTO("Account successfully created, check your email to activate it"));
    }

    @GetMapping("/confirm")
    @Operation( summary = "confirm a user", description = "method for confirm a user")
    @ApiResponse(responseCode = "200", description = "Account successfully activated")
    @ApiResponse(responseCode = "400", description = " Invalid activation token")
    @ApiResponse(responseCode = "500", description = "Server error")
    public ResponseEntity<MessageResponseDTO> activate(@RequestParam String token) {
        userConfirmationService.confirmAccount(token);
        return ResponseEntity.ok(new MessageResponseDTO("Account successfully activated"));
    }

    @PutMapping("/update")
    @Operation( summary = "update a user", description = "method for update a user")
    @ApiResponse(responseCode = "200", description = "Data successfully updated")
    @ApiResponse(responseCode = "401", description = " Access not authorized: Missing or invalid token")
    @ApiResponse(responseCode = "500", description = "server error")
    public ResponseEntity<MessageResponseDTO> updateUser(@RequestBody UpdateUserRequestDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        userUpdateService.updateUser(email, dto);
        return ResponseEntity.ok(new MessageResponseDTO("Data successfully updated"));
    }

    @PostMapping("/forgot-password")
    @Operation( summary = "forgot password", description = "method for request a new password")
    @ApiResponse(responseCode = "200", description = "if the email exists, we will send recovery instructions")
    @ApiResponse(responseCode = "400", description = "User not found")
    @ApiResponse(responseCode = "500", description = "Server error")
    public ResponseEntity<MessageResponseDTO> forgotPassword(@RequestBody ForgotPasswordRequestDTO dto) {
        userRecoveryService.sendEmailRecovery(dto.email());
        return ResponseEntity.ok(new MessageResponseDTO("If the email exists, we will send recovery instructions"));
    }

    @PostMapping("/reset-password")
    @Operation( summary = "reset password", description = "method to reset user password")
    @ApiResponse(responseCode = "200", description = "Password successfully reset")
    @ApiResponse(responseCode = "400", description = "Invalid or expired token")
    @ApiResponse(responseCode = "500", description = "server error")
    public ResponseEntity<MessageResponseDTO> resetPassword(@RequestBody ResetPasswordRequestDTO dto) {
        userRecoveryService.resetPassword(dto.resetToken(), dto.newPassword());
        return ResponseEntity.ok().body(new MessageResponseDTO("Password successfully reset"));
    }
}
