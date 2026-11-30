package co.edu.uniajc.agrovalle.service;

/** Indica que no se encontró la finca solicitada. */
public class FincaNoEncontradaException extends RuntimeException {
  public FincaNoEncontradaException(Long id) {
    super("La finca " + id + " no existe o no pertenece al agricultor autenticado");
  }
}
