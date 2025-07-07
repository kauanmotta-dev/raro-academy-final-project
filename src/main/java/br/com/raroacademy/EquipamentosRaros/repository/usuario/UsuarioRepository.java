package br.com.raroacademy.EquipamentosRaros.repository.usuario;

import br.com.raroacademy.EquipamentosRaros.domain.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
