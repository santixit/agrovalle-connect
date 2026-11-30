package co.edu.uniajc.agrovalle.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Código que identifica la nueva parcela dentro de su finca. */
public record RegistroParcelaRequest(
    @NotBlank @Size(max = 80) String codigo) { }
