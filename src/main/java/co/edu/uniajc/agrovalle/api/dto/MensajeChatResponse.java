package co.edu.uniajc.agrovalle.api.dto;

import co.edu.uniajc.agrovalle.domain.MensajeContacto;
import java.time.LocalDateTime;

public record MensajeChatResponse(Long id, Long remitenteId, String rolRemitente,
    String correoRemitente, String mensaje, LocalDateTime enviadoEn) {
  public static MensajeChatResponse from(MensajeContacto mensaje) {
    return new MensajeChatResponse(mensaje.getId(), mensaje.getRemitente().getId(),
        mensaje.getRemitente().getRol().name(), mensaje.getRemitente().getCorreo(),
        mensaje.getContenido(), mensaje.getEnviadoEn());
  }
}
