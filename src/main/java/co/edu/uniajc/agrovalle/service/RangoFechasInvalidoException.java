package co.edu.uniajc.agrovalle.service;

/** Indica que la fecha inicial del reporte es posterior a la fecha final. */
public class RangoFechasInvalidoException extends RuntimeException {
  public RangoFechasInvalidoException() {
    super("La fecha inicial debe ser anterior o igual a la fecha final");
  }
}
