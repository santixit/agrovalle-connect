package co.edu.uniajc.agrovalle.api.dto;

import java.math.BigDecimal;

/** Precio promedio por kilogramo de una categoría y número de transacciones analizadas. */
public record PrecioRegionalResponse(String categoria, String moneda,
    BigDecimal promedioPorKg, int transaccionesAnalizadas) { }
