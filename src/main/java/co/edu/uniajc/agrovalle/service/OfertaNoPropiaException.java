package co.edu.uniajc.agrovalle.service;

/** Indica que el agricultor carece de titularidad para realizar la operación solicitada. */
public class OfertaNoPropiaException extends RuntimeException {
  public OfertaNoPropiaException(Long id) {
    super("La oferta " + id + " no pertenece al agricultor autenticado");
  }
}
