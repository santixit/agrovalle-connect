package co.edu.uniajc.agrovalle.service;

/** Indica que el cambio de estado solicitado para la oferta no está permitido. */
public class EstadoProductoInvalidoException extends RuntimeException {
  public EstadoProductoInvalidoException() {
    super("Estado incompatible con la disponibilidad actual del producto");
  }
}
