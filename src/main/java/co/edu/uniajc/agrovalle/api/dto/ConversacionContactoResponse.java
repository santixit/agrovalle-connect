package co.edu.uniajc.agrovalle.api.dto;

import co.edu.uniajc.agrovalle.domain.Contacto;
import java.time.LocalDateTime;

/** Resumen de la conversación con sus participantes, producto y mensaje inicial. */
public record ConversacionContactoResponse(Long id, String comprador, String agricultor,
    String producto, String mensajeInicial, LocalDateTime recibidaEn) {
  /** Obtiene los nombres de los participantes y de la oferta a partir del contacto. */
  public static ConversacionContactoResponse from(Contacto contacto) {
    return new ConversacionContactoResponse(contacto.getId(), contacto.getComprador().getNombre(),
        contacto.getAgricultor().getNombre(), contacto.getProducto().getNombre(),
        contacto.getMensaje(), contacto.getCreadoEn());
  }
}
