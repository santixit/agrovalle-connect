package co.edu.uniajc.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import co.edu.uniajc.agrovalle.api.dto.RegistroAgricultorRequest;
import co.edu.uniajc.agrovalle.domain.Agricultor;
import co.edu.uniajc.agrovalle.domain.Usuario;
import co.edu.uniajc.agrovalle.domain.UsuarioFactory;
import co.edu.uniajc.agrovalle.repository.AgricultorRepository;
import co.edu.uniajc.agrovalle.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

class AgricultorServiceTest {

  private final AgricultorRepository agricultores = mock(AgricultorRepository.class);
  private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
  private final UsuarioFactory fabrica = mock(UsuarioFactory.class);
  private final AgricultorService servicio = new AgricultorService(agricultores, usuarios, fabrica);

  @Test
  void rechazaCorreoSinContrasena() {
    assertThrows(DatosCuentaInvalidosException.class,
        () -> servicio.registrar(solicitud("ana@example.test", null)));

    verificarQueNoSeGuardoElRegistro();
  }

  @Test
  void rechazaContrasenaSinCorreo() {
    assertThrows(DatosCuentaInvalidosException.class,
        () -> servicio.registrar(solicitud(null, "clave-de-prueba")));

    verificarQueNoSeGuardoElRegistro();
  }

  @Test
  void rechazaCorreoCompuestoSoloPorEspacios() {
    assertThrows(DatosCuentaInvalidosException.class,
        () -> servicio.registrar(solicitud("   ", "clave-de-prueba")));

    verificarQueNoSeGuardoElRegistro();
  }

  @Test
  void detectaCorreoDuplicadoAunqueCambienLasMayusculasYLosEspacios() {
    when(usuarios.existsByCorreoIgnoreCase("ana@example.test")).thenReturn(true);

    assertThrows(CorreoDuplicadoException.class,
        () -> servicio.registrar(solicitud(" ANA@EXAMPLE.TEST ", "clave-de-prueba")));

    verify(usuarios).existsByCorreoIgnoreCase("ana@example.test");
    verificarQueNoSeGuardoElRegistro();
  }

  private RegistroAgricultorRequest solicitud(String correo, String contrasena) {
    return new RegistroAgricultorRequest(
        "Ana Ruiz", "TEST-HU01", "CC", "0000000000", "Dagua", correo, contrasena);
  }

  private void verificarQueNoSeGuardoElRegistro() {
    verify(agricultores, never()).save(any(Agricultor.class));
    verify(usuarios, never()).save(any(Usuario.class));
    verifyNoInteractions(fabrica);
  }
}