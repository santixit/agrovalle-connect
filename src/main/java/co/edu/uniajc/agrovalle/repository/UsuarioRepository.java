package co.edu.uniajc.agrovalle.repository;

import co.edu.uniajc.agrovalle.domain.Usuario;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Busca cuentas por correo sin distinguir mayúsculas y cuenta los registros por período. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
  Optional<Usuario> findByCorreoIgnoreCase(String correo);

  boolean existsByCorreoIgnoreCase(String correo);

  long countByCreadoEnBetween(LocalDateTime inicio, LocalDateTime fin);
}
