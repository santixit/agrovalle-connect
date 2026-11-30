package co.edu.uniajc.agrovalle.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ProductoUbicacionTest {

  private final Producto producto = new Producto("Mango", "Frutas", "Dagua", true);
  private final Agricultor ana = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
  private final Agricultor luis = new Agricultor("Luis Pérez", "TEST-2", "Dagua");

  @Test
  void sinFincaPermiteCambiarTitularYConservaElMunicipio() {
    ProductoUbicacion ubicacion = ProductoUbicacion.sinFinca(producto, ana, " Dagua ");

    assertSame(ana, ubicacion.getAgricultorActual());
    ubicacion.transferirTitularSinFinca(luis);

    assertSame(luis, ubicacion.getAgricultorActual());
    assertEquals("Dagua", ubicacion.getMunicipio());
    assertNull(ubicacion.getNombreFinca());
    assertNull(ubicacion.getCodigoParcela());
  }

  @Test
  void enParcelaUsaLosDatosDeLaFincaYProtegeAlResponsable() {
    Finca finca = new Finca(ana, "El Mango", "Dagua", "Vereda de prueba");
    Parcela parcela = new Parcela(finca, "P-01", ana);
    ProductoUbicacion ubicacion = ProductoUbicacion.enParcela(producto, parcela);

    assertEquals("El Mango", ubicacion.getNombreFinca());
    assertEquals("P-01", ubicacion.getCodigoParcela());
    assertEquals("Dagua", ubicacion.getMunicipio());

    assertThrows(IllegalStateException.class,
        () -> ubicacion.transferirTitularSinFinca(luis));
    assertSame(ana, ubicacion.getAgricultorActual());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = "   ")
  void sinFincaExigeUnMunicipio(String municipio) {
    assertThrows(IllegalArgumentException.class,
        () -> ProductoUbicacion.sinFinca(producto, ana, municipio));
  }

  @Test
  void enParcelaExigeUnaParcela() {
    assertThrows(IllegalArgumentException.class,
        () -> ProductoUbicacion.enParcela(producto, null));
  }
}