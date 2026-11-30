package co.edu.uniajc.agrovalle.api.dto;

import co.edu.uniajc.agrovalle.domain.EstadoProducto;
import jakarta.validation.constraints.NotNull;

/** Estado que el agricultor solicita para su oferta. */
public record EstadoProductoRequest(@NotNull EstadoProducto estado) { }
