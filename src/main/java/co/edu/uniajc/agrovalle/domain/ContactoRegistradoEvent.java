package co.edu.uniajc.agrovalle.domain;

/** Datos del contacto recién registrado que permiten notificar al agricultor. */
public record ContactoRegistradoEvent(Long usuarioAgricultorId, Long contactoId,
    String nombreProducto) { }
