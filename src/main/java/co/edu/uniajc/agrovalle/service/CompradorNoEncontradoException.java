package co.edu.uniajc.agrovalle.service;

/** Indica que no se encontró el perfil de comprador requerido para la operación. */
public class CompradorNoEncontradoException extends RuntimeException {
  public CompradorNoEncontradoException() {
    super("La cuenta autenticada no tiene un perfil de comprador");
  }
}
