package co.edu.uniajc.agrovalle.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Texto que un participante envía a una conversación de contacto. */
public record MensajeChatRequest(@NotBlank @Size(max = 1000) String mensaje) { }
