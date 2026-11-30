package co.edu.uniajc.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import co.edu.uniajc.agrovalle.api.dto.RegistroCompradorRequest;
import co.edu.uniajc.agrovalle.domain.UsuarioFactory;
import co.edu.uniajc.agrovalle.repository.CompradorRepository;
import co.edu.uniajc.agrovalle.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

class CompradorServiceTest {

  @Test
  void rechazaCorreoDuplicadoSinCrearCuentaNiComprador() {
    CompradorRepository compradores = mock(CompradorRepository.class);
    UsuarioRepository usuarios = mock(UsuarioRepository.class);
    UsuarioFactory fabrica = mock(UsuarioFactory.class);
    CompradorService servicio = new CompradorService(compradores, usuarios, fabrica);

    when(usuarios.existsByCorreoIgnoreCase("ana@example.test")).thenReturn(true);
    RegistroCompradorRequest solicitud = new RegistroCompradorRequest(
        "Ana Ruiz", " ANA@EXAMPLE.TEST ", "clave-de-prueba",
        "CC", "TEST-COMPRA", "0000000000", "Tienda");

    assertThrows(CorreoDuplicadoException.class, () -> servicio.registrar(solicitud));

    verify(usuarios).existsByCorreoIgnoreCase("ana@example.test");
    verifyNoMoreInteractions(usuarios);
    verifyNoInteractions(fabrica, compradores);
  }
}