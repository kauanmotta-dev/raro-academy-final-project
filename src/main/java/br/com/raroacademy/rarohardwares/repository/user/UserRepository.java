package br.com.raroacademy.rarohardwares.repository.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
    User findByResetPasswordToken(String resetToken);
    User findByConfirmationToken(String confirmationToken);
}
