package co.edu.uniajc.agrovalle.repository;

import co.edu.uniajc.agrovalle.domain.Contacto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {
  long countByCreadoEnBetween(LocalDateTime inicio, LocalDateTime fin);

  List<Contacto> findByAgricultor_Usuario_IdOrderByCreadoEnDesc(Long usuarioId);

  List<Contacto> findByComprador_Usuario_IdOrderByCreadoEnDesc(Long usuarioId);
}
