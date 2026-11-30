package co.edu.uniajc.agrovalle.api.dto;

import java.time.LocalDate;

/** Totales de registros de usuarios, ofertas y contactos en el período consultado. */
public record ReporteActividadResponse(LocalDate desde, LocalDate hasta,
    long usuariosRegistrados, long ofertasPublicadas, long contactosRegistrados) { }
