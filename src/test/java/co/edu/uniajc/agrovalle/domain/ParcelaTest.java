package co.edu.uniajc.agrovalle.domain;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ParcelaTest {

  private final Agricultor ana = agricultorConId(1L, "Ana Ruiz");
  private final Finca finca = new Finca(ana, "El Mango", "Dagua", "Vereda de prueba");
  private final Parcela parcela = new Parcela(finca, "P-01", ana);

  @Test
  void transfiereLaParcelaAOtroAgricultorRegistrado() {
    Agricultor luis = agricultorConId(2L, "Luis Pérez");

    parcela.transferirResponsabilidadA(luis);

    assertSame(luis, parcela.getAgricultorResponsableActual());
  }

  @Test
  void conservaAlResponsableSiFaltaElNuevoAgricultor() {
    comprobarRechazo(null);
  }

  @Test
  void conservaAlResponsableSiElNuevoAgricultorNoTieneId() {
    Agricultor sinRegistrar = new Agricultor("Luis Pérez", "TEST-2", "Dagua");

    comprobarRechazo(sinRegistrar);
  }

  @Test
  void rechazaElMismoIdAunqueSeaOtroObjeto() {
    Agricultor mismaPersona = agricultorConId(1L, "Ana Ruiz");

    comprobarRechazo(mismaPersona);
  }

  private void comprobarRechazo(Agricultor candidato) {
    assertThrows(IllegalArgumentException.class,
        () -> parcela.transferirResponsabilidadA(candidato));
    assertSame(ana, parcela.getAgricultorResponsableActual());
  }

  private static Agricultor agricultorConId(Long id, String nombre) {
    Agricultor agricultor = new Agricultor(nombre, "TEST-" + id, "Dagua");
    ReflectionTestUtils.setField(agricultor, "id", id);
    return agricultor;
  }
}