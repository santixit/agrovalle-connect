package co.edu.uniajc.agrovalle.domain;

/** Identifica al comprador y al pedido afectados por una transición de estado. */
public record PedidoEstadoCambiadoEvent(Long usuarioCompradorId, Long pedidoId,
    EstadoPedido estado, String detalle) { }
