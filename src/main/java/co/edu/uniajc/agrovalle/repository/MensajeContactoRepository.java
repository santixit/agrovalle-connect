package co.edu.uniajc.agrovalle.repository;

import co.edu.uniajc.agrovalle.domain.MensajeContacto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensajeContactoRepository extends JpaRepository<MensajeContacto, Long> {
  List<MensajeContacto> findByContacto_IdOrderByEnviadoEnAscIdAsc(Long contactoId);
}
