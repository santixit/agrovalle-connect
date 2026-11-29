package co.edu.uniajc.agrovalle.domain;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class TransferenciaProductoTest {

  private final Producto mango = new Producto("Mango", "Frutas", "Dagua", true);
  private final Agricultor ana = agricultorConId(1L, "Ana Ruiz");
  private final Agricultor luis = agricultorConId(2L, "Luis Pérez");

  @Test
  void transferenciaValidaConservaProductoTitularesYFecha() {
    TransferenciaProducto transferencia = new TransferenciaProducto(mango, ana, luis);

    assertSame(mango, transferencia.getProducto());
    assertSame(ana, transferencia.getAgricultorAnterior());
    assertSame(luis, transferencia.getAgricultorNuevo());
    assertNotNull(transferencia.getFechaTransferencia());
  }

  @Test
  void rechazaTransferenciaSinProducto() {
    assertThrows(IllegalArgumentException.class,
        () -> new TransferenciaProducto(null, ana, luis));
  }

  @Test
  void rechazaTransferenciaSinAgricultorAnterior() {
    assertThrows(IllegalArgumentException.class,
        () -> new TransferenciaProducto(mango, null, luis));
  }

  @Test
  void rechazaTransferenciaSinAgricultorNuevo() {
    assertThrows(IllegalArgumentException.class,
        () -> new TransferenciaProducto(mango, ana, null));
  }

  @Test
  void rechazaTransferenciaEntreDosObjetosConElMismoId() {
    Agricultor mismaTitular = agricultorConId(1L, "Ana Ruiz");

    assertThrows(IllegalArgumentException.class,
        () -> new TransferenciaProducto(mango, ana, mismaTitular));
  }

  private static Agricultor agricultorConId(Long id, String nombre) {
    Agricultor agricultor = new Agricultor(nombre, "TEST-" + id, "Dagua");
    ReflectionTestUtils.setField(agricultor, "id", id);
    return agricultor;
  }
}
