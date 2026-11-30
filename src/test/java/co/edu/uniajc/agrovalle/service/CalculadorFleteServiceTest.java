package co.edu.uniajc.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class CalculadorFleteServiceTest {
  private final CalculadorFleteService calculador = new CalculadorFleteService(Map.of(
      "Dagua", new FleteDaguaStrategy(),
      "Buga", new FleteBugaStrategy(),
      "Tulua", new FleteTuluaStrategy()));

  @Test
  void calculaTarifaDeDaguaConCargoBase() {
    assertEquals(new BigDecimal("65000.00"), calculador.calcular("Dagua", new BigDecimal("50")));
  }

  @Test
  void seleccionaTarifaPorMunicipioIgnorandoMayusculasYTildes() {
    assertEquals(new BigDecimal("40000.00"), calculador.calcular("BUGA", new BigDecimal("50")));
    assertEquals(new BigDecimal("47500.00"), calculador.calcular("Tulua", new BigDecimal("50")));
  }

  @Test
  void rechazaMunicipiosSinEstrategiaYPesosInvalidos() {
    assertThrows(MunicipioFleteNoSoportadoException.class,
        () -> calculador.calcular("Cali", new BigDecimal("50")));
    assertThrows(IllegalArgumentException.class,
        () -> calculador.calcular("Dagua", BigDecimal.ZERO));
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = { "", "   " })
  void exigeUnMunicipioParaCotizarElFlete(String municipio) {
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> calculador.calcular(municipio, BigDecimal.TEN));

    assertEquals("El municipio de destino es obligatorio", error.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = { "Dagua", "Buga", "Tuluá" })
  void exigeUnPesoParaCadaMunicipio(String municipio) {
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> calculador.calcular(municipio, null));

    assertEquals("El peso del despacho debe ser mayor que cero", error.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = { "Dagua", "Buga", "Tuluá" })
  void rechazaPesosNegativosEnCadaMunicipio(String municipio) {
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> calculador.calcular(municipio, BigDecimal.ONE.negate()));

    assertEquals("El peso del despacho debe ser mayor que cero", error.getMessage());
  }
}
