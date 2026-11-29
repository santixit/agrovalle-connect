package co.edu.uniajc.agrovalle.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import co.edu.uniajc.agrovalle.service.CorreoDuplicadoException;
import co.edu.uniajc.agrovalle.service.DatosCuentaInvalidosException;
import co.edu.uniajc.agrovalle.service.EstadoProductoInvalidoException;
import co.edu.uniajc.agrovalle.service.MunicipioFleteNoSoportadoException;
import co.edu.uniajc.agrovalle.service.ProductoNoEncontradoException;
import co.edu.uniajc.agrovalle.service.RangoFechasInvalidoException;
import co.edu.uniajc.agrovalle.service.TransicionPedidoInvalidaException;
import jakarta.validation.ConstraintViolationException;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void correoDuplicadoDevuelveConflicto() {
        ResponseEntity<Map<String, String>> respuesta = handler
                .cuentaInvalida(new CorreoDuplicadoException("prueba@example.com"));

        assertEquals(409, respuesta.getStatusCode().value());
    }

    @Test
    void datosDeCuentaInvalidosDevuelvenSolicitudIncorrecta() {
        ResponseEntity<Map<String, String>> respuesta = handler.cuentaInvalida(new DatosCuentaInvalidosException());

        assertEquals(400, respuesta.getStatusCode().value());
    }

    @Test
    void productoNoEncontradoDevuelve404() {
        assertStatus(
                404,
                handler.productoNoEncontrado(new ProductoNoEncontradoException(1L)));
    }

    @Test
    void conflictoDeEstadoDevuelve409() {
        assertStatus(
                409,
                handler.conflictoEstado(new TransicionPedidoInvalidaException()));
    }

    @Test
    void credencialesInvalidasDevuelven401() {
        assertStatus(
                401,
                handler.credencialesInvalidas(
                        new BadCredentialsException("credenciales inválidas")));
    }

    @Test
    void conflictoDePersistenciaDevuelve409() {
        assertStatus(
                409,
                handler.conflictoDePersistencia(
                        new DataIntegrityViolationException("conflicto de prueba")));
    }

    @Test
    void municipioNoSoportadoDevuelve400() {
        assertStatus(
                400,
                handler.municipioFleteNoSoportado(
                        new MunicipioFleteNoSoportadoException("Dagua")));
    }

    @Test
    void argumentoInvalidoDevuelve400() {
        assertStatus(
                400,
                handler.argumentoInvalido(
                        new IllegalArgumentException("argumento inválido")));
    }

    @Test
    void estadoDeProductoInvalidoDevuelve400() {
        assertStatus(
                400,
                handler.estadoProductoInvalido(
                        new EstadoProductoInvalidoException()));
    }

    @Test
    void rangoDeFechasInvalidoDevuelve400() {
        assertStatus(
                400,
                handler.rangoFechasInvalido(
                        new RangoFechasInvalidoException()));
    }

    @Test
    void parametroInvalidoDevuelve400() {
        assertStatus(
                400,
                handler.parametroInvalido(
                        new ConstraintViolationException(Set.of())));
    }

    private void assertStatus(
            int esperado,
            ResponseEntity<Map<String, String>> respuesta) {
        assertEquals(esperado, respuesta.getStatusCode().value());
    }

    @Test
    void mensajeDeValidacionSeIncluyeEnLaRespuesta() {
        MethodArgumentNotValidException excepcion = excepcionConMensajes("El nombre es obligatorio");

        ResponseEntity<Map<String, String>> respuesta = handler.datosInvalidos(excepcion);

        assertEquals(400, respuesta.getStatusCode().value());
        assertEquals(
                "Revisa los datos: El nombre es obligatorio",
                respuesta.getBody().get("error"));
    }

    @Test
    void mensajesVaciosDevuelvenUnMensajeGeneral() {
        MethodArgumentNotValidException excepcion = excepcionConMensajes(null, "   ");

        ResponseEntity<Map<String, String>> respuesta = handler.datosInvalidos(excepcion);

        assertEquals(400, respuesta.getStatusCode().value());
        assertEquals(
                "Los datos enviados no son válidos",
                respuesta.getBody().get("error"));
    }

    private MethodArgumentNotValidException excepcionConMensajes(
            String... mensajes) {
        BeanPropertyBindingResult resultado = new BeanPropertyBindingResult(new Object(), "request");

        for (int i = 0; i < mensajes.length; i++) {
            resultado.addError(
                    new FieldError("request", "campo" + i, mensajes[i]));
        }

        return new MethodArgumentNotValidException(null, resultado);
    }
}