package br.com.raroacademy.EquipamentosRaro.repository.usuario;

import br.com.raroacademy.EquipamentosRaro.domain.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
