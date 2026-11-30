package co.edu.uniajc.agrovalle.service;

/** Indica que no se encontró el pedido solicitado. */
public class PedidoNoEncontradoException extends RuntimeException {
  public PedidoNoEncontradoException(Long id) {
    super("No existe el pedido " + id + " o no está disponible para esta cuenta");
  }
}
