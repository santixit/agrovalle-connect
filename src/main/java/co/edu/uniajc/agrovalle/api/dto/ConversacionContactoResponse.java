package co.edu.uniajc.agrovalle.api.dto;

import co.edu.uniajc.agrovalle.domain.Contacto;
import java.time.LocalDateTime;

public record ConversacionContactoResponse(Long id, String comprador, String agricultor,
    String producto, String mensajeInicial, LocalDateTime recibidaEn) {
  public static ConversacionContactoResponse from(Contacto contacto) {
    return new ConversacionContactoResponse(contacto.getId(), contacto.getComprador().getNombre(),
        contacto.getAgricultor().getNombre(), contacto.getProducto().getNombre(),
        contacto.getMensaje(), contacto.getCreadoEn());
  }
}
