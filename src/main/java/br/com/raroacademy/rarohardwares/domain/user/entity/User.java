package br.com.raroacademy.rarohardwares.domain.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String name;
    private String email;
    private String password;
    private String resetPasswordToken;
    private LocalDateTime resetPasswordExpiresAt;
    private String confirmationToken;
    private LocalDateTime confirmationTokenExpiresAt;
    private Boolean active;
}
