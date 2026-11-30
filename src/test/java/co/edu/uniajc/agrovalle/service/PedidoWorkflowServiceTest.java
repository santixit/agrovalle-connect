package co.edu.uniajc.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import co.edu.uniajc.agrovalle.domain.Comprador;
import co.edu.uniajc.agrovalle.domain.EstadoPedido;
import co.edu.uniajc.agrovalle.domain.Pedido;
import co.edu.uniajc.agrovalle.repository.EventoTrazabilidadRepository;
import co.edu.uniajc.agrovalle.repository.PedidoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.uniajc.agrovalle.domain.Agricultor;
import co.edu.uniajc.agrovalle.domain.DetallePedido;
import co.edu.uniajc.agrovalle.domain.Producto;
import co.edu.uniajc.agrovalle.domain.Usuario;
import java.util.Optional;

class PedidoWorkflowServiceTest {

    private final PedidoRepository pedidos = mock(PedidoRepository.class);
    private final EventoTrazabilidadRepository eventos = mock(EventoTrazabilidadRepository.class);
    private final ApplicationEventPublisher publicador = mock(ApplicationEventPublisher.class);
    private final PedidoWorkflowService servicio = new PedidoWorkflowService(pedidos, eventos, publicador);

    private final Pedido pedido = new Pedido(mock(Comprador.class));

    @Test
    void rechazaEnviarADespachoUnPedidoPendiente() {
        assertThrows(TransicionPedidoInvalidaException.class,
                () -> servicio.iniciarDespacho(pedido));

        verificarQueSiguePendiente();
    }

    @Test
    void rechazaSacarARutaUnPedidoPendiente() {
        assertThrows(TransicionPedidoInvalidaException.class,
                () -> servicio.registrarSalidaEnRuta(pedido));

        verificarQueSiguePendiente();
    }

    @Test
    void rechazaEntregarUnPedidoPendiente() {
        assertThrows(TransicionPedidoInvalidaException.class,
                () -> servicio.entregar(pedido));

        verificarQueSiguePendiente();
    }

    private void verificarQueSiguePendiente() {
        assertEquals(EstadoPedido.PENDIENTE, pedido.getEstado());
        verifyNoInteractions(pedidos, eventos, publicador);
    }

    @Test
    void otroAgricultorNoPuedeConfirmarUnPedidoPendiente() {
        prepararPedidoDeOtroAgricultor();

        assertThrows(TransicionPedidoInvalidaException.class,
                () -> servicio.confirmar(20L, 7L));

        verificarRechazoSinGuardar(EstadoPedido.PENDIENTE);
    }

    @Test
    void otroAgricultorNoPuedePrepararUnPedidoConfirmado() {
        prepararPedidoDeOtroAgricultor();
        pedido.cambiarEstado(EstadoPedido.CONFIRMADO);

        assertThrows(TransicionPedidoInvalidaException.class,
                () -> servicio.preparar(20L, 7L));

        verificarRechazoSinGuardar(EstadoPedido.CONFIRMADO);
    }

    private void prepararPedidoDeOtroAgricultor() {
        Usuario propietario = mock(Usuario.class);
        when(propietario.getId()).thenReturn(99L);

        Agricultor agricultor = mock(Agricultor.class);
        when(agricultor.getUsuario()).thenReturn(propietario);

        Producto producto = mock(Producto.class);
        when(producto.getAgricultor()).thenReturn(agricultor);

        DetallePedido detalle = mock(DetallePedido.class);
        when(detalle.getProducto()).thenReturn(producto);
        pedido.agregarDetalle(detalle);

        when(pedidos.findById(20L)).thenReturn(Optional.of(pedido));
    }

    private void verificarRechazoSinGuardar(EstadoPedido estadoOriginal) {
        assertEquals(estadoOriginal, pedido.getEstado());
        verify(pedidos, never()).save(any(Pedido.class));
        verifyNoInteractions(eventos, publicador);
    }

    @Test
    void rechazaConfirmarPorSegundaVez() {
        pedido.cambiarEstado(EstadoPedido.CONFIRMADO);
        when(pedidos.findById(20L)).thenReturn(Optional.of(pedido));

        assertThrows(TransicionPedidoInvalidaException.class,
                () -> servicio.confirmar(20L, 7L));

        verificarRechazoSinGuardar(EstadoPedido.CONFIRMADO);
    }

    @Test
    void rechazaPrepararAntesDeConfirmar() {
        when(pedidos.findById(20L)).thenReturn(Optional.of(pedido));

        assertThrows(TransicionPedidoInvalidaException.class,
                () -> servicio.preparar(20L, 7L));

        verificarRechazoSinGuardar(EstadoPedido.PENDIENTE);
    }

    @Test
    void rechazaConfirmarUnPedidoConProductoSinAgricultor() {
        comprobarRechazoPorTitularIncompleto(null);
    }

    @Test
    void rechazaConfirmarUnPedidoConAgricultorSinUsuario() {
        Agricultor agricultor = mock(Agricultor.class);
        when(agricultor.getUsuario()).thenReturn(null);

        comprobarRechazoPorTitularIncompleto(agricultor);
    }

    private void comprobarRechazoPorTitularIncompleto(Agricultor agricultor) {
        Producto producto = mock(Producto.class);
        when(producto.getAgricultor()).thenReturn(agricultor);

        DetallePedido detalle = mock(DetallePedido.class);
        when(detalle.getProducto()).thenReturn(producto);
        pedido.agregarDetalle(detalle);
        when(pedidos.findById(20L)).thenReturn(Optional.of(pedido));

        assertThrows(TransicionPedidoInvalidaException.class,
                () -> servicio.confirmar(20L, 7L));

        verificarRechazoSinGuardar(EstadoPedido.PENDIENTE);
    }

    @Test
    void enviaADespachoDirectamenteDesdeConfirmado() {
        prepararUsuarioComprador();
        pedido.cambiarEstado(EstadoPedido.CONFIRMADO);

        servicio.iniciarDespacho(pedido);

        assertEquals(EstadoPedido.EN_DESPACHO, pedido.getEstado());
        verify(pedidos).save(pedido);
    }

    @Test
    void entregaDirectamenteDesdeDespacho() {
        prepararUsuarioComprador();
        pedido.cambiarEstado(EstadoPedido.EN_DESPACHO);

        servicio.entregar(pedido);

        assertEquals(EstadoPedido.ENTREGADO, pedido.getEstado());
        verify(pedidos).save(pedido);
    }

    private void prepararUsuarioComprador() {
        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(7L);
        when(pedido.getComprador().getUsuario()).thenReturn(usuario);
    }
}