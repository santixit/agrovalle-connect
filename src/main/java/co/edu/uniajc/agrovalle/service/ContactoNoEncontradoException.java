package co.edu.uniajc.agrovalle.service;

public class ContactoNoEncontradoException extends RuntimeException {
  public ContactoNoEncontradoException(Long id) {
    super("No existe el contacto " + id + " o no está disponible para esta cuenta");
  }
}
