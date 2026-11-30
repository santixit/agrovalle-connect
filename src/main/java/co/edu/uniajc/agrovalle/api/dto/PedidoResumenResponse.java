package co.edu.uniajc.agrovalle.api.dto;

import co.edu.uniajc.agrovalle.domain.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Resumen del pedido con los datos del comprador y los productos solicitados. */
public record PedidoResumenResponse(Long id, String estado, LocalDateTime creadoEn,
    String comprador, String correoComprador, String telefonoComprador,
    List<LineaPedido> productos) {
  /** Proyecta cada detalle con la cantidad y el precio por kilogramo registrados en el pedido. */
  public static PedidoResumenResponse from(Pedido pedido) {
    List<LineaPedido> lineas = pedido.getDetalles().stream().map(detalle ->
        new LineaPedido(detalle.getProducto().getId(), detalle.getProducto().getNombre(),
            detalle.getCantidadKg(), detalle.getPrecioPorKg())).toList();
    return new PedidoResumenResponse(pedido.getId(), pedido.getEstado().name(),
        pedido.getCreadoEn(), pedido.getComprador().getNombre(),
        pedido.getComprador().getUsuario().getCorreo(), pedido.getComprador().getTelefono(),
        lineas);
  }

  /** Producto, peso solicitado y precio unitario de una línea del pedido. */
  public record LineaPedido(Long productoId, String nombre, BigDecimal cantidadKg,
      BigDecimal precioPorKg) { }
}
