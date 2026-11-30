package co.edu.uniajc.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import co.edu.uniajc.agrovalle.api.dto.ReservaRequest;
import co.edu.uniajc.agrovalle.domain.Comprador;
import co.edu.uniajc.agrovalle.domain.EstadoProducto;
import co.edu.uniajc.agrovalle.domain.Producto;
import co.edu.uniajc.agrovalle.domain.ReglasDisponibilidad;
import co.edu.uniajc.agrovalle.domain.StockInsuficienteException;
import co.edu.uniajc.agrovalle.repository.CompradorRepository;
import co.edu.uniajc.agrovalle.repository.EventoTrazabilidadRepository;
import co.edu.uniajc.agrovalle.repository.PedidoRepository;
import co.edu.uniajc.agrovalle.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import co.edu.uniajc.agrovalle.api.dto.ReservaCarritoRequest;
import co.edu.uniajc.agrovalle.api.dto.ReservaItemRequest;
import co.edu.uniajc.agrovalle.domain.Agricultor;
import co.edu.uniajc.agrovalle.domain.Usuario;
import java.time.LocalDate;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;

import co.edu.uniajc.agrovalle.domain.Pedido;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReservaServiceTest {

    private final CompradorRepository compradores = mock(CompradorRepository.class);
    private final ProductoRepository productos = mock(ProductoRepository.class);
    private final PedidoRepository pedidos = mock(PedidoRepository.class);
    private final EventoTrazabilidadRepository eventos = mock(EventoTrazabilidadRepository.class);
    private final ReglasDisponibilidad reglas = mock(ReglasDisponibilidad.class);
    private final CalculadorDescuentoAgricola descuentos = mock(CalculadorDescuentoAgricola.class);
    private final ReservaService servicio = new ReservaService(compradores, productos, pedidos, eventos, reglas,
            descuentos);

    @Test
    void rechazaOfertaPausadaAunqueTengaDiezKilos() {
        Producto mango = new Producto("Mango", "Frutas", "Dagua", true);
        mango.actualizarCantidad(BigDecimal.TEN);
        mango.cambiarEstado(EstadoProducto.PAUSADO);

        comprobarReservaRechazada(mango, "10");

        assertEquals(BigDecimal.TEN, mango.getCantidadKg());
        assertEquals(EstadoProducto.PAUSADO, mango.getEstado());
    }

    @Test
    void ofertaInactivaSinCantidadRegistradaInformaCeroKilos() {
        Producto mango = new Producto("Mango", "Frutas", "Dagua", false);

        comprobarReservaRechazada(mango, "0");
    }

    private void comprobarReservaRechazada(Producto producto, String kilosEsperados) {
        when(compradores.findByUsuario_Id(7L)).thenReturn(Optional.of(mock(Comprador.class)));
        when(productos.buscarParaActualizar(20L)).thenReturn(Optional.of(producto));

        StockInsuficienteException error = assertThrows(StockInsuficienteException.class,
                () -> servicio.reservar(7L, new ReservaRequest(20L, BigDecimal.ONE)));

        assertEquals("Cantidad solicitada supera el inventario disponible: "
                + kilosEsperados + " kg", error.getMessage());
        verifyNoInteractions(pedidos, eventos, descuentos);
    }

    @Test
    void rechazaCarritoCuandoElProductoNoTieneAgricultor() {
        comprobarCarritoSinTitularIdentificable(null);
    }

    @Test
    void rechazaCarritoCuandoElAgricultorNoTieneUsuario() {
        Agricultor agricultor = mock(Agricultor.class);
        when(agricultor.getUsuario()).thenReturn(null);

        comprobarCarritoSinTitularIdentificable(agricultor);
    }

    @Test
    void rechazaCarritoCuandoElUsuarioDelAgricultorNoTieneId() {
        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(null);

        Agricultor agricultor = mock(Agricultor.class);
        when(agricultor.getUsuario()).thenReturn(usuario);

        comprobarCarritoSinTitularIdentificable(agricultor);
    }

    private void comprobarCarritoSinTitularIdentificable(Agricultor agricultor) {
        Producto mango = Producto.sinFinca(agricultor, "Dagua", "Mango", "Frutas",
                BigDecimal.TEN, BigDecimal.ONE, LocalDate.now());
        when(compradores.findByUsuario_Id(7L)).thenReturn(Optional.of(mock(Comprador.class)));
        when(productos.buscarParaActualizar(20L)).thenReturn(Optional.of(mango));

        ReservaCarritoRequest carrito = new ReservaCarritoRequest(
                List.of(new ReservaItemRequest(20L, BigDecimal.ONE)));

        assertThrows(TransicionPedidoInvalidaException.class,
                () -> servicio.reservarCarrito(7L, carrito));

        assertEquals(BigDecimal.TEN, mango.getCantidadKg());
        verifyNoInteractions(pedidos, eventos, descuentos);
    }

    @Test
    void carritoRechazaOfertaPausadaYConservaLosDiezKilos() {
        Producto mango = new Producto("Mango", "Frutas", "Dagua", true);
        mango.actualizarCantidad(BigDecimal.TEN);
        mango.cambiarEstado(EstadoProducto.PAUSADO);

        comprobarCarritoConOfertaInactiva(mango, "10");

        assertEquals(BigDecimal.TEN, mango.getCantidadKg());
        assertEquals(EstadoProducto.PAUSADO, mango.getEstado());
    }

    @Test
    void carritoInformaCeroKilosSiLaOfertaInactivaNoTieneCantidad() {
        Producto mango = new Producto("Mango", "Frutas", "Dagua", false);

        comprobarCarritoConOfertaInactiva(mango, "0");
    }

    private void comprobarCarritoConOfertaInactiva(Producto producto, String kilosEsperados) {
        when(compradores.findByUsuario_Id(7L)).thenReturn(Optional.of(mock(Comprador.class)));
        when(productos.buscarParaActualizar(20L)).thenReturn(Optional.of(producto));

        ReservaCarritoRequest carrito = new ReservaCarritoRequest(
                List.of(new ReservaItemRequest(20L, BigDecimal.ONE)));

        StockInsuficienteException error = assertThrows(StockInsuficienteException.class,
                () -> servicio.reservarCarrito(7L, carrito));

        assertEquals("Cantidad solicitada supera el inventario disponible: "
                + kilosEsperados + " kg", error.getMessage());
        verifyNoInteractions(pedidos, eventos, descuentos);
    }

    @ParameterizedTest
    @CsvSource({
            "4, 6, DISPONIBLE",
            "10, 0, AGOTADO"
    })
    void reservaIndividualDescuentaLosKilosYActualizaLaOferta(
            int kilosReservados, int kilosRestantes, EstadoProducto estadoEsperado) {
        BigDecimal cantidad = BigDecimal.valueOf(kilosReservados);
        BigDecimal precio = BigDecimal.valueOf(4000);

        Producto mango = Producto.sinFinca(
                new Agricultor("Ana Ruiz", "TEST-1", "Dagua"),
                "Dagua", "Mango", "Frutas", BigDecimal.TEN, precio, LocalDate.now());

        when(compradores.findByUsuario_Id(7L)).thenReturn(Optional.of(mock(Comprador.class)));
        when(productos.buscarParaActualizar(20L)).thenReturn(Optional.of(mango));
        when(descuentos.calcularPrecioUnitario(cantidad, precio)).thenReturn(precio);
        when(pedidos.save(any(Pedido.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        var respuesta = servicio.reservar(7L, new ReservaRequest(20L, cantidad));

        assertEquals(BigDecimal.valueOf(kilosRestantes), mango.getCantidadKg());
        assertEquals(estadoEsperado, mango.getEstado());
        assertEquals("PENDIENTE", respuesta.estado());
        assertEquals(cantidad, respuesta.cantidadKg());
        assertEquals(precio, respuesta.precioPorKg());
    }
}