package co.edu.uniajc.agrovalle.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProductoInventarioTest {

    private final Producto producto = new Producto("Mango", "Frutas", "Dagua", true);

    @Test
    void cantidadCeroAgotaElProducto() {
        producto.actualizarCantidad(BigDecimal.ZERO);

        assertEquals(BigDecimal.ZERO, producto.getCantidadKg());
        assertEquals(EstadoProducto.AGOTADO, producto.getEstado());
        assertFalse(producto.isActivo());
    }

    @ParameterizedTest
    @EnumSource(value = EstadoProducto.class, names = { "AGOTADO", "RESERVADO" })
    void reponerInventarioVuelveADisponibilizarElProducto(EstadoProducto estadoInicial) {
        producto.cambiarEstado(estadoInicial);

        producto.actualizarCantidad(BigDecimal.TEN);

        assertEquals(BigDecimal.TEN, producto.getCantidadKg());
        assertEquals(EstadoProducto.DISPONIBLE, producto.getEstado());
        assertTrue(producto.isActivo());
    }

    @Test
    void reponerInventarioConservaLaPausaDelAgricultor() {
        producto.cambiarEstado(EstadoProducto.PAUSADO);

        producto.actualizarCantidad(BigDecimal.TEN);

        assertEquals(BigDecimal.TEN, producto.getCantidadKg());
        assertEquals(EstadoProducto.PAUSADO, producto.getEstado());
        assertFalse(producto.isActivo());
    }

    @Test
    void cantidadesInvalidasConservanElInventarioAnterior() {
        producto.actualizarCantidad(BigDecimal.TEN);

        assertThrows(IllegalArgumentException.class,
                () -> producto.actualizarCantidad(null));
        assertEquals(BigDecimal.TEN, producto.getCantidadKg());

        assertThrows(IllegalArgumentException.class,
                () -> producto.actualizarCantidad(BigDecimal.ONE.negate()));
        assertEquals(BigDecimal.TEN, producto.getCantidadKg());
        assertEquals(EstadoProducto.DISPONIBLE, producto.getEstado());
    }

    @Test
    void rechazaEstadoNuloYConservaElEstadoAnterior() {
        producto.cambiarEstado(EstadoProducto.PAUSADO);

        assertThrows(IllegalArgumentException.class, () -> producto.cambiarEstado(null));

        assertEquals(EstadoProducto.PAUSADO, producto.getEstado());
        assertFalse(producto.isActivo());
    }

    @Test
    void productoSinUbicacionDevuelveDatosDeUbicacionNulos() {
        Producto sinUbicacion = new Producto();

        assertNull(sinUbicacion.getMunicipio());
        assertNull(sinUbicacion.getFinca());
        assertNull(sinUbicacion.getAgricultor());
        assertNull(sinUbicacion.getParcela());
    }
}