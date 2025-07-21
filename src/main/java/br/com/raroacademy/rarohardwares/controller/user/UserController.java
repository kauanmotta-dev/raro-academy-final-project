package br.com.raroacademy.rarohardwares.controller.user;

import java.util.List;
import br.com.raroacademy.rarohardwares.domain.user.dto.*;
import br.com.raroacademy.rarohardwares.service.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

import br.com.raroacademy.rarohardwares.domain.message.dto.MessageResponseDTO;
import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UserRepository;

@Slf4j
@RestController
@RequestMapping("user")
@RequiredArgsConstructor
@Tag(name="user", description = "Controller responsible for creating, updating, and managing user data")
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;

    @Operation(
            summary = "Get all employees",
            description = "returns a list of all registered users",
            security = @SecurityRequirement(name = "bearerAuth")
    )

    @ApiResponse( responseCode = "200", description = "List returned successfully")

    @GetMapping
    public List<User> listAll() {
        log.info("Starting GET /user - List all users");
        List<User> users =  userRepository.findAll();
        log.info("Finished GET /user - Returned {} users", users.size());
        return users;
    }

    @Operation(
            summary = "user login",
            description = "Authenticates the user using email and password. If successful, returns a JWT token to be used for authenticated requests."
    )

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "user logged",
                    content = @Content(schema = @Schema(implementation = LoginResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "email not registered", content = @Content),
            @ApiResponse(responseCode = "500", description = "server error", content = @Content)
    })

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequest) {
        log.info("Starting POST /user/login - Login attempt for email: {}", loginRequest.email());
        String accessToken = userService.login(loginRequest.email(), loginRequest.password());
        log.info("Finished POST /user/login - Login successful for email: {}", loginRequest.email());
        return ResponseEntity.ok(new LoginResponseDTO(accessToken));
    }

    @Operation( summary = "create user",
            description = "Registers a user. Confirmation is sent after creation"
    )

    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Account successfully created, check your email to activate it",
                    content = @Content(schema = @Schema(implementation = MessageResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "User with this email already exists", content =@Content),
            @ApiResponse(responseCode = "500", description = "Server error", content = @Content)
    })

    @PostMapping("/create")
    public ResponseEntity<MessageResponseDTO> register(@RequestBody CreateUserRequestDTO dto) {
        log.info("Starting POST /user/create - Creating user with email: {}", dto.email());
        userService.create(dto);
        log.info("Finished POST /user/create - User created with email: {}", dto.email());
        return ResponseEntity.ok(new MessageResponseDTO("Account successfully created, check your email to activate it"));
    }

    @Operation(
            summary = "confirm a user",
            description = "Confirms a user registration using a verification token"
    )

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account successfully activated",
                    content = @Content(schema = @Schema(implementation = MessageResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = " Invalid activation token", content = @Content),
            @ApiResponse(responseCode = "500", description = "Server error", content = @Content)
    })

    @GetMapping("/confirm")
    public ResponseEntity<MessageResponseDTO> activate(@RequestParam String token) {
        log.info("Starting GET /user/confirm - Account activation attempt with token");
        userService.confirmAccount(token);
        log.info("Finished GET /user/confirm - Account activated");
        return ResponseEntity.ok(new MessageResponseDTO("Account successfully activated"));
    }

    @Operation(
            summary = "update a user",
            description = "Updates user information",
            security = @SecurityRequirement(name = "bearerAuth")
    )

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Data successfully updated",
                    content = @Content(schema = @Schema(implementation = UserResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = " Access not authorized: Missing or invalid token", content = @Content),
            @ApiResponse(responseCode = "500", description = "server error", content = @Content)
    })

    @PutMapping("/update")
    public ResponseEntity<MessageResponseDTO> updateUser(@RequestBody UpdateUserRequestDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Starting PUT /user/update - Updating user data for email: {}", email);
        userService.updateUser(email, dto);
        log.info("Finished PUT /user/update - Updated user data for email: {}", email);
        return ResponseEntity.ok(new MessageResponseDTO("Data successfully updated"));
    }

    @Operation(
            summary = "forgot password",
            description = "Initiates the password reset process by sending a recovery email to the user"
    )

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "if the email exists, we will send recovery instructions",
                    content = @Content(schema = @Schema(implementation = MessageResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Server error", content = @Content)
    })

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponseDTO> forgotPassword(@RequestBody ForgotPasswordRequestDTO dto) {
        log.info("Starting POST /user/forgot-password - Password recovery requested for email: {}", dto.email());
        userService.sendEmailRecovery(dto.email());
        log.info("Finished POST /user/forgot-password - Password recovery email sent (if email exists) for email: {}", dto.email());
        return ResponseEntity.ok(new MessageResponseDTO("If the email exists, we will send recovery instructions"));
    }

    @Operation(
            summary = "reset password",
            description = "Resets the user's password using a valid recovery token"
    )

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password successfully reset",
                    content = @Content(schema = @Schema(implementation = MessageResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid or expired token", content = @Content),
            @ApiResponse(responseCode = "500", description = "server error", content = @Content)
    })

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponseDTO> resetPassword(@RequestBody ResetPasswordRequestDTO dto) {
        log.info("Starting POST /user/reset-password - Resetting password with token");
        userService.resetPassword(dto.resetToken(), dto.newPassword());
        log.info("Finished POST /user/reset-password - Password reset successful");
        return ResponseEntity.ok().body(new MessageResponseDTO("Password successfully reset"));
    }
}
