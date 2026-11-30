package co.edu.uniajc.agrovalle.api.dto;

import co.edu.uniajc.agrovalle.domain.Despacho;
import java.time.LocalDate;

/** Datos de seguimiento del despacho, incluidos el destino, el peso y el flete. */
public record DespachoResponse(Long id, Long pedidoId, String estado,
    LocalDate fechaProgramada, String franjaHoraria, String ruta, String municipioDestino,
    java.math.BigDecimal pesoTotalKg, java.math.BigDecimal costoFlete) {
  /** Reúne la programación del despacho y el identificador de su pedido. */
  public static DespachoResponse from(Despacho despacho) {
    return new DespachoResponse(despacho.getId(), despacho.getPedido().getId(),
        despacho.getEstado().name(), despacho.getFechaProgramada(),
        despacho.getFranjaHoraria(), despacho.getRuta(), despacho.getMunicipioDestino(),
        despacho.getPesoTotalKg(), despacho.getCostoFlete());
  }
}
