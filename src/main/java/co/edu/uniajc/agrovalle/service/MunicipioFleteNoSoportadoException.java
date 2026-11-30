package co.edu.uniajc.agrovalle.service;

/** Indica que no existe una estrategia de flete para el municipio solicitado. */
public class MunicipioFleteNoSoportadoException extends RuntimeException {
  public MunicipioFleteNoSoportadoException(String municipio) {
    super("No hay una tarifa de flete configurada para el municipio: " + municipio);
  }
}
