package co.edu.uniajc.agrovalle.api.dto;

import co.edu.uniajc.agrovalle.domain.Contacto;
import java.time.LocalDateTime;

public record ContactoRecibidoResponse(Long id, String comprador, String correo,
    String telefono, String producto, String mensaje, String estado, LocalDateTime recibidoEn) {
  public static ContactoRecibidoResponse from(Contacto contacto) {
    return new ContactoRecibidoResponse(contacto.getId(), contacto.getComprador().getNombre(),
        contacto.getComprador().getUsuario().getCorreo(), contacto.getComprador().getTelefono(),
        contacto.getProducto().getNombre(), contacto.getMensaje(), contacto.getEstado().name(),
        contacto.getCreadoEn());
  }
}
