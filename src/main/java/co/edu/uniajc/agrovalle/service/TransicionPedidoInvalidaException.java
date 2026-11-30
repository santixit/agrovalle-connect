package co.edu.uniajc.agrovalle.service;

/** Indica que no se cumplen las condiciones para avanzar el pedido al estado solicitado. */
public class TransicionPedidoInvalidaException extends RuntimeException {
  public TransicionPedidoInvalidaException() {
    super("El pedido no está en un estado que permita esta operación");
  }
}
