package co.edu.uniajc.agrovalle.api.dto;

import jakarta.validation.constraints.NotNull;

/** Identificador del agricultor que asumirá la responsabilidad del producto. */
public record TransferirProductoRequest(@NotNull Long nuevoAgricultorId) { }
