package co.edu.uniajc.agrovalle.service;

/** Indica que no se encontró la oferta requerida para la operación. */
public class ProductoNoEncontradoException extends RuntimeException {
  public ProductoNoEncontradoException(Long id) {
    super("No existe una oferta activa con identificador " + id);
  }
}
