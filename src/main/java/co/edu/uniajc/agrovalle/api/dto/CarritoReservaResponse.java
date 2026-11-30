package co.edu.uniajc.agrovalle.api.dto;

import java.util.List;

/** Pedidos generados al reservar el carrito, agrupados por agricultor. */
public record CarritoReservaResponse(List<PedidoResumenResponse> pedidos) { }
