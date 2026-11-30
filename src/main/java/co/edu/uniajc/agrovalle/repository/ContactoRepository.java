package co.edu.uniajc.agrovalle.repository;

import co.edu.uniajc.agrovalle.domain.Contacto;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Consulta los contactos de cada participante y cuenta los creados durante un período. */
public interface ContactoRepository extends JpaRepository<Contacto, Long> {
  long countByCreadoEnBetween(LocalDateTime inicio, LocalDateTime fin);

  List<Contacto> findByAgricultor_Usuario_IdOrderByCreadoEnDesc(Long usuarioId);

  List<Contacto> findByComprador_Usuario_IdOrderByCreadoEnDesc(Long usuarioId);
}
