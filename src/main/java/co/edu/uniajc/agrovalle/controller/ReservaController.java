package co.edu.uniajc.agrovalle.controller;

import co.edu.uniajc.agrovalle.api.dto.CarritoReservaResponse;
import co.edu.uniajc.agrovalle.api.dto.ReservaCarritoRequest;
import co.edu.uniajc.agrovalle.api.dto.ReservaRequest;
import co.edu.uniajc.agrovalle.api.dto.ReservaResponse;
import co.edu.uniajc.agrovalle.service.ReservaService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Recibe reservas individuales y de carrito del comprador autenticado. */
@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {
  private final ReservaService reservaService;

  public ReservaController(ReservaService reservaService) {
    this.reservaService = reservaService;
  }

  /** Reserva la cantidad solicitada de una oferta y devuelve la ubicación de la reserva. */
  @PostMapping
  public ResponseEntity<ReservaResponse> reservar(@AuthenticationPrincipal Jwt jwt,
      @Valid @RequestBody ReservaRequest request) {
    ReservaResponse response = reservaService.reservar(Long.valueOf(jwt.getSubject()), request);
    return ResponseEntity.created(URI.create("/api/v1/reservas/" + response.id()))
        .body(response);
  }

  /** Reserva los productos del carrito y devuelve los pedidos creados. */
  @PostMapping("/carrito")
  public ResponseEntity<CarritoReservaResponse> reservarCarrito(
      @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ReservaCarritoRequest request) {
    CarritoReservaResponse response = reservaService.reservarCarrito(
        Long.valueOf(jwt.getSubject()), request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
}
