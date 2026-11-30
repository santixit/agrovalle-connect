package co.edu.uniajc.agrovalle.service;

/** Indica que los datos aportados no permiten crear la cuenta solicitada. */
public class DatosCuentaInvalidosException extends RuntimeException {
  public DatosCuentaInvalidosException() {
    super("Debe enviar correo y contraseña juntos para crear una cuenta de acceso");
  }
}
