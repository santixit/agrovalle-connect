package co.edu.uniajc.agrovalle.service;

import co.edu.uniajc.agrovalle.domain.EstadoPedido;
import co.edu.uniajc.agrovalle.domain.EventoTrazabilidad;
import co.edu.uniajc.agrovalle.domain.Pedido;
import co.edu.uniajc.agrovalle.domain.PedidoEstadoCambiadoEvent;
import co.edu.uniajc.agrovalle.repository.EventoTrazabilidadRepository;
import co.edu.uniajc.agrovalle.repository.PedidoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Valida las transiciones de un pedido y registra los eventos asociados al cambio. */
@Service
public class PedidoWorkflowService {
  private final PedidoRepository pedidoRepository;
  private final EventoTrazabilidadRepository eventoRepository;
  private final ApplicationEventPublisher eventPublisher;

  /** Conecta la persistencia del pedido con su historial y la publicación de eventos. */
  public PedidoWorkflowService(PedidoRepository pedidoRepository,
      EventoTrazabilidadRepository eventoRepository, ApplicationEventPublisher eventPublisher) {
    this.pedidoRepository = pedidoRepository;
    this.eventoRepository = eventoRepository;
    this.eventPublisher = eventPublisher;
  }

  /** Confirma la reserva tras comprobar el estado y el agricultor al que pertenece. */
  @Transactional
  public void confirmar(Long pedidoId, Long usuarioAgricultorId) {
    Pedido pedido = pedidoRepository.findById(pedidoId)
        .orElseThrow(() -> new PedidoNoEncontradoException(pedidoId));
    if (pedido.getEstado() != EstadoPedido.PENDIENTE || !perteneceA(pedido, usuarioAgricultorId)) {
      throw new TransicionPedidoInvalidaException();
    }
    actualizar(pedido, EstadoPedido.CONFIRMADO, "Reserva confirmada por el agricultor");
  }

  /** Inicia la preparación del pedido confirmado que corresponde al agricultor. */
  @Transactional
  public void preparar(Long pedidoId, Long usuarioAgricultorId) {
    Pedido pedido = pedidoRepository.findById(pedidoId)
        .orElseThrow(() -> new PedidoNoEncontradoException(pedidoId));
    if (pedido.getEstado() != EstadoPedido.CONFIRMADO || !perteneceA(pedido, usuarioAgricultorId)) {
      throw new TransicionPedidoInvalidaException();
    }
    actualizar(pedido, EstadoPedido.PREPARANDO, "Agricultor inició la preparación del pedido");
  }

  /** Registra el paso a despacho tras validar el estado actual del pedido. */
  @Transactional
  public void iniciarDespacho(Pedido pedido) {
    if (pedido.getEstado() != EstadoPedido.CONFIRMADO
        && pedido.getEstado() != EstadoPedido.PREPARANDO) {
      throw new TransicionPedidoInvalidaException();
    }
    actualizar(pedido, EstadoPedido.EN_DESPACHO, "Despacho programado");
  }

  /** Registra la salida a ruta de un pedido en despacho. */
  @Transactional
  public void registrarSalidaEnRuta(Pedido pedido) {
    if (pedido.getEstado() != EstadoPedido.EN_DESPACHO) {
      throw new TransicionPedidoInvalidaException();
    }
    actualizar(pedido, EstadoPedido.EN_RUTA, "El despacho salió a ruta");
  }

  /** Registra la entrega del pedido desde un estado admitido por el flujo. */
  @Transactional
  public void entregar(Pedido pedido) {
    if (pedido.getEstado() != EstadoPedido.EN_DESPACHO
        && pedido.getEstado() != EstadoPedido.EN_RUTA) {
      throw new TransicionPedidoInvalidaException();
    }
    actualizar(pedido, EstadoPedido.ENTREGADO, "Entrega completada");
  }

  private boolean perteneceA(Pedido pedido, Long usuarioAgricultorId) {
    return pedido.getDetalles().stream().allMatch(detalle ->
        detalle.getProducto().getAgricultor() != null
            && detalle.getProducto().getAgricultor().getUsuario() != null
            && detalle.getProducto().getAgricultor().getUsuario().getId()
                .equals(usuarioAgricultorId));
  }

  private void actualizar(Pedido pedido, EstadoPedido estado, String descripcion) {
    pedido.cambiarEstado(estado);
    pedidoRepository.save(pedido);
    eventoRepository.save(new EventoTrazabilidad(pedido, estado, descripcion));
    eventPublisher.publishEvent(new PedidoEstadoCambiadoEvent(
        pedido.getComprador().getUsuario().getId(), pedido.getId(), estado, descripcion));
  }
}
