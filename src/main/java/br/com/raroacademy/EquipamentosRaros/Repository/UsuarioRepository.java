package br.com.raroacademy.EquipamentosRaros.Repository;

import br.com.raroacademy.EquipamentosRaros.Entity.Usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
