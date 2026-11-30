package co.edu.uniajc.agrovalle.service;

/** Indica que la conversación solicitada no está disponible para el usuario. */
public class ContactoNoEncontradoException extends RuntimeException {
  public ContactoNoEncontradoException(Long id) {
    super("No existe el contacto " + id + " o no está disponible para esta cuenta");
  }
}
