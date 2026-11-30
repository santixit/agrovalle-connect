package co.edu.uniajc.agrovalle.service;

/** Indica que el correo solicitado ya pertenece a una cuenta. */
public class CorreoDuplicadoException extends RuntimeException {
  public CorreoDuplicadoException(String correo) {
    super("El correo ya está registrado: " + correo);
  }
}
