package co.edu.uniajc.agrovalle.controller;

import co.edu.uniajc.agrovalle.api.dto.ContactoRequest;
import co.edu.uniajc.agrovalle.api.dto.ContactoResponse;
import co.edu.uniajc.agrovalle.api.dto.ConversacionContactoResponse;
import co.edu.uniajc.agrovalle.api.dto.MensajeChatRequest;
import co.edu.uniajc.agrovalle.api.dto.MensajeChatResponse;
import co.edu.uniajc.agrovalle.service.ContactoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Expone las conversaciones entre compradores y agricultores sobre una oferta. */
@RestController
@RequestMapping("/api/v1/contactos")
public class ContactoController {
  private final ContactoService contactoService;

  public ContactoController(ContactoService contactoService) {
    this.contactoService = contactoService;
  }

  /** Inicia un contacto en nombre del comprador identificado por el token. */
  @PostMapping
  public ResponseEntity<ContactoResponse> contactar(@AuthenticationPrincipal Jwt jwt,
      @Valid @RequestBody ContactoRequest request) {
    ContactoResponse response = contactoService.contactar(Long.valueOf(jwt.getSubject()), request);
    return ResponseEntity.created(URI.create("/api/v1/contactos/" + response.id()))
        .body(response);
  }

  @GetMapping("/mias")
  public List<ConversacionContactoResponse> listarMios(@AuthenticationPrincipal Jwt jwt) {
    return contactoService.listarMios(Long.valueOf(jwt.getSubject()));
  }

  @GetMapping("/{contactoId}/mensajes")
  public List<MensajeChatResponse> listarMensajes(@AuthenticationPrincipal Jwt jwt,
      @PathVariable Long contactoId) {
    return contactoService.listarMensajes(Long.valueOf(jwt.getSubject()), contactoId);
  }

  @PostMapping("/{contactoId}/mensajes")
  public MensajeChatResponse enviarMensaje(@AuthenticationPrincipal Jwt jwt,
      @PathVariable Long contactoId, @Valid @RequestBody MensajeChatRequest request) {
    return contactoService.enviarMensaje(Long.valueOf(jwt.getSubject()), contactoId, request);
  }
}
