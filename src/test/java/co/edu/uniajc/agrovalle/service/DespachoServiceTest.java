package co.edu.uniajc.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import co.edu.uniajc.agrovalle.api.dto.ProgramarDespachoRequest;
import co.edu.uniajc.agrovalle.domain.Agricultor;
import co.edu.uniajc.agrovalle.domain.DetallePedido;
import co.edu.uniajc.agrovalle.domain.Pedido;
import co.edu.uniajc.agrovalle.domain.Producto;
import co.edu.uniajc.agrovalle.domain.Usuario;
import co.edu.uniajc.agrovalle.repository.DespachoRepository;
import co.edu.uniajc.agrovalle.repository.PedidoRepository;
import co.edu.uniajc.agrovalle.repository.TransaccionPrecioRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DespachoServiceTest {

  private final PedidoRepository pedidos = mock(PedidoRepository.class);
  private final DespachoRepository despachos = mock(DespachoRepository.class);
  private final PedidoWorkflowService workflow = mock(PedidoWorkflowService.class);
  private final TransaccionPrecioRepository precios = mock(TransaccionPrecioRepository.class);
  private final CalculadorFleteService fletes = mock(CalculadorFleteService.class);

  private final DespachoService servicio =
      new DespachoService(pedidos, despachos, workflow, precios, fletes);

  @Test
  void rechazaLasTresOperacionesSiElProductoNoTieneAgricultor() {
    comprobarRechazo(null);
  }

  @Test
  void rechazaLasTresOperacionesSiElAgricultorNoTieneUsuario() {
    Agricultor agricultor = mock(Agricultor.class);
    when(agricultor.getUsuario()).thenReturn(null);

    comprobarRechazo(agricultor);
  }

  @Test
  void rechazaLasTresOperacionesSiElProductoPerteneceAOtroUsuario() {
    Usuario propietario = mock(Usuario.class);
    when(propietario.getId()).thenReturn(99L);
    Agricultor agricultor = mock(Agricultor.class);
    when(agricultor.getUsuario()).thenReturn(propietario);

    comprobarRechazo(agricultor);
  }

  private void comprobarRechazo(Agricultor agricultorDelProducto) {
    Long solicitanteId = 7L;
    Long pedidoId = 20L;
    Producto producto = mock(Producto.class);
    when(producto.getAgricultor()).thenReturn(agricultorDelProducto);
    DetallePedido detalle = mock(DetallePedido.class);
    when(detalle.getProducto()).thenReturn(producto);
    Pedido pedido = mock(Pedido.class);
    when(pedido.getDetalles()).thenReturn(List.of(detalle));
    when(pedidos.findById(pedidoId)).thenReturn(Optional.of(pedido));

    ProgramarDespachoRequest solicitud = new ProgramarDespachoRequest(
        pedidoId, LocalDate.now().plusDays(1), "Mañana", "Ruta 1", "Dagua");

    assertThrows(TransicionPedidoInvalidaException.class,
        () -> servicio.programar(solicitanteId, solicitud));
    assertThrows(TransicionPedidoInvalidaException.class,
        () -> servicio.marcarEnRuta(solicitanteId, pedidoId));
    assertThrows(TransicionPedidoInvalidaException.class,
        () -> servicio.marcarEntregado(solicitanteId, pedidoId));

    verifyNoInteractions(despachos, workflow, precios, fletes);
  }
}