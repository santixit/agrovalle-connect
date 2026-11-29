package co.edu.uniajc.agrovalle.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class PedidoTest {

  private final Pedido pedido = new Pedido(mock(Comprador.class));

  @Test
  void rechazaUnDetalleNuloYConservaLaListaVacia() {
    assertThrows(IllegalArgumentException.class, () -> pedido.agregarDetalle(null));

    assertTrue(pedido.getDetalles().isEmpty());
  }

  @Test
  void rechazaUnEstadoNuloYConservaLaUltimaActualizacion() {
    pedido.cambiarEstado(EstadoPedido.CONFIRMADO);
    LocalDateTime ultimaActualizacion = pedido.getActualizadoEn();

    assertThrows(IllegalArgumentException.class, () -> pedido.cambiarEstado(null));

    assertEquals(EstadoPedido.CONFIRMADO, pedido.getEstado());
    assertEquals(ultimaActualizacion, pedido.getActualizadoEn());
  }
}