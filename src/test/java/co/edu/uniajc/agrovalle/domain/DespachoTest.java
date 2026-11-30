package co.edu.uniajc.agrovalle.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DespachoTest {

  private final Despacho despacho = new Despacho(
      mock(Pedido.class), LocalDate.of(2026, 12, 1), "Mañana", "Ruta 1",
      "Dagua", BigDecimal.TEN, new BigDecimal("5000.00"));

  @Test
  void permiteEntregarDirectamenteUnDespachoProgramado() {
    assertEquals(EstadoDespacho.PROGRAMADO, despacho.getEstado());

    despacho.marcarEntregado();

    assertEquals(EstadoDespacho.ENTREGADO, despacho.getEstado());
  }

  @Test
  void permiteSalirARutaYDespuesEntregar() {
    despacho.marcarEnRuta();
    assertEquals(EstadoDespacho.EN_RUTA, despacho.getEstado());

    despacho.marcarEntregado();
    assertEquals(EstadoDespacho.ENTREGADO, despacho.getEstado());
  }

  @Test
  void rechazaUnaSegundaSalidaARutaYConservaElEstado() {
    despacho.marcarEnRuta();

    assertThrows(IllegalStateException.class, despacho::marcarEnRuta);
    assertEquals(EstadoDespacho.EN_RUTA, despacho.getEstado());
  }

  @Test
  void unDespachoEntregadoRechazaOtraEntregaYLaVueltaARuta() {
    despacho.marcarEntregado();

    assertThrows(IllegalStateException.class, despacho::marcarEntregado);
    assertThrows(IllegalStateException.class, despacho::marcarEnRuta);
    assertEquals(EstadoDespacho.ENTREGADO, despacho.getEstado());
  }
}