package co.edu.uniajc.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import co.edu.uniajc.agrovalle.api.dto.ContactoRequest;
import co.edu.uniajc.agrovalle.domain.Agricultor;
import co.edu.uniajc.agrovalle.domain.Comprador;
import co.edu.uniajc.agrovalle.domain.Contacto;
import co.edu.uniajc.agrovalle.domain.Producto;
import co.edu.uniajc.agrovalle.repository.CompradorRepository;
import co.edu.uniajc.agrovalle.repository.ContactoRepository;
import co.edu.uniajc.agrovalle.repository.MensajeContactoRepository;
import co.edu.uniajc.agrovalle.repository.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class ContactoServiceTest {

  private final CompradorRepository compradores = mock(CompradorRepository.class);
  private final ProductoRepository productos = mock(ProductoRepository.class);
  private final ContactoRepository contactos = mock(ContactoRepository.class);
  private final MensajeContactoRepository mensajes = mock(MensajeContactoRepository.class);
  private final ApplicationEventPublisher eventos = mock(ApplicationEventPublisher.class);
  private final ContactoService servicio = new ContactoService(
      compradores, productos, contactos, mensajes, eventos);

  private final Producto mango = mock(Producto.class);
  private final ContactoRequest solicitud = new ContactoRequest(20L, "¿Cuándo se cosecha?");

  @BeforeEach
  void prepararOfertaActiva() {
    when(compradores.findByUsuario_Id(7L)).thenReturn(Optional.of(mock(Comprador.class)));
    when(productos.findById(20L)).thenReturn(Optional.of(mango));
    when(mango.isActivo()).thenReturn(true);
  }

  @Test
  void rechazaElContactoSiLaOfertaNoTieneAgricultor() {
    when(mango.getAgricultor()).thenReturn(null);

    var error = assertThrows(IllegalStateException.class,
        () -> servicio.contactar(7L, solicitud));

    assertEquals("La oferta no tiene un agricultor asociado", error.getMessage());
    verifyNoInteractions(contactos, mensajes, eventos);
  }

  @Test
  void guardaElContactoSinNotificarSiElAgricultorNoTieneUsuario() {
    Agricultor agricultor = mock(Agricultor.class);
    when(agricultor.getId()).thenReturn(12L);
    when(agricultor.getUsuario()).thenReturn(null);
    when(mango.getAgricultor()).thenReturn(agricultor);
    when(mango.getId()).thenReturn(20L);
    when(contactos.save(any(Contacto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

    var respuesta = servicio.contactar(7L, solicitud);

    assertEquals(Long.valueOf(20L), respuesta.productoId());
    assertEquals(Long.valueOf(12L), respuesta.agricultorId());
    verify(contactos).save(any(Contacto.class));
    verifyNoInteractions(eventos);
  }
}