package co.edu.uniajc.agrovalle.api.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import co.edu.uniajc.agrovalle.domain.Agricultor;
import co.edu.uniajc.agrovalle.domain.Finca;
import co.edu.uniajc.agrovalle.domain.Parcela;
import co.edu.uniajc.agrovalle.domain.Producto;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class OfertaDetalleResponseTest {

  @Test
  void muestraElAgricultorYLaFincaDeLaParcela() {
    Agricultor ana = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
    Finca finca = new Finca(ana, "El Mango", "Dagua", "Vereda de prueba");
    Parcela parcela = new Parcela(finca, "P-01", ana);
    Producto mango = Producto.enParcela(
        parcela, "Mango", "Frutas", BigDecimal.TEN, BigDecimal.ONE, LocalDate.now());

    OfertaDetalleResponse detalle = OfertaDetalleResponse.from(mango);

    assertEquals("Ana Ruiz", detalle.agricultor());
    assertEquals("El Mango", detalle.finca());
    assertEquals("Dagua", detalle.municipio());
  }

  @Test
  void conservaLosDatosDeLaOfertaCuandoFaltanAgricultorYFinca() {
    Producto mango = new Producto("Mango", "Frutas", "Dagua", true);

    OfertaDetalleResponse detalle = OfertaDetalleResponse.from(mango);

    assertEquals("Mango", detalle.nombre());
    assertEquals("Dagua", detalle.municipio());
    assertNull(detalle.agricultor());
    assertNull(detalle.finca());
  }
}