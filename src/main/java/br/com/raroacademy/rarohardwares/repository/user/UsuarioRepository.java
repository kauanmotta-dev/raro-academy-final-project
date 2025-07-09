package br.com.raroacademy.rarohardwares.repository.user;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<User, Long> {

}
