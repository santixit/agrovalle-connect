package co.edu.uniajc.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import co.edu.uniajc.agrovalle.api.dto.EstadoProductoRequest;
import co.edu.uniajc.agrovalle.api.dto.ProductoResponse;
import co.edu.uniajc.agrovalle.api.dto.PublicarProductoRequest;
import co.edu.uniajc.agrovalle.domain.Agricultor;
import co.edu.uniajc.agrovalle.domain.EstadoProducto;
import co.edu.uniajc.agrovalle.domain.Parcela;
import co.edu.uniajc.agrovalle.domain.Producto;
import co.edu.uniajc.agrovalle.domain.RolUsuario;
import co.edu.uniajc.agrovalle.domain.Usuario;
import co.edu.uniajc.agrovalle.repository.AgricultorRepository;
import co.edu.uniajc.agrovalle.repository.FincaRepository;
import co.edu.uniajc.agrovalle.repository.ProductoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import co.edu.uniajc.agrovalle.repository.ParcelaRepository;
import static org.mockito.Mockito.mock;

import co.edu.uniajc.agrovalle.domain.Finca;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Isolated tests for offer creation and owner-authorized state changes. */
@ExtendWith(MockitoExtension.class)
class GestionProductoServiceTest {

        @Mock
        private ProductoRepository productoRepository;

        @Mock
        private AgricultorRepository agricultorRepository;

        @Mock
        private FincaRepository fincaRepository;

        @InjectMocks
        private GestionProductoService gestionProductoService;

        @Test
        void publicarNormalizaCamposYGuardaOferta() {
                Agricultor agricultor = new Agricultor(
                                new Usuario("ana@example.test", "hash", RolUsuario.AGRICULTOR),
                                "Ana Ruiz", "TEST-1", "Dagua");
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(agricultor));
                when(productoRepository.save(any(Producto.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));
                PublicarProductoRequest solicitud = new PublicarProductoRequest(" Mango ", " Frutas ",
                                " Dagua ", new BigDecimal("12.00"), new BigDecimal("4000.00"),
                                LocalDate.now().plusDays(1), null);

                ProductoResponse respuesta = gestionProductoService.publicar(7L, solicitud);

                assertEquals("Mango", respuesta.nombre());
                assertEquals("Frutas", respuesta.categoria());
                assertEquals("Dagua", respuesta.municipio());
                verify(agricultorRepository).findByUsuario_Id(7L);
                verify(productoRepository).save(any(Producto.class));
                verifyNoInteractions(fincaRepository);
        }

        @Test
        void publicarRechazaFincaQueNoPerteneceAlAgricultor() {
                Agricultor agricultor = new Agricultor(
                                new Usuario("ana@example.test", "hash", RolUsuario.AGRICULTOR),
                                "Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(agricultor, "id", 12L);
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(agricultor));
                when(fincaRepository.findByIdAndAgricultor_Id(4L, 12L)).thenReturn(Optional.empty());
                PublicarProductoRequest solicitud = new PublicarProductoRequest("Mango", "Frutas", "Dagua",
                                BigDecimal.ONE, BigDecimal.ONE, LocalDate.now().plusDays(1), 4L);

                assertThrows(FincaNoEncontradaException.class,
                                () -> gestionProductoService.publicar(7L, solicitud));

                verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        void actualizarEstadoRechazaOfertaDeOtroAgricultor() {
                Agricultor propietario = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(propietario, "id", 12L);
                Agricultor solicitante = new Agricultor("Luis Pérez", "TEST-2", "Palmira");
                ReflectionTestUtils.setField(solicitante, "id", 13L);
                Producto producto = new Producto(propietario, null, "Mango", "Frutas", "Dagua",
                                BigDecimal.TEN, BigDecimal.ONE, LocalDate.now());
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(solicitante));
                when(productoRepository.buscarParaActualizar(20L)).thenReturn(Optional.of(producto));

                assertThrows(OfertaNoPropiaException.class, () -> gestionProductoService.actualizarEstado(
                                7L, 20L, new EstadoProductoRequest(EstadoProducto.AGOTADO)));

                verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        void actualizarEstadoNoPublicaOfertaSinInventario() {
                Agricultor agricultor = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(agricultor, "id", 12L);
                Producto producto = new Producto(agricultor, null, "Mango", "Frutas", "Dagua",
                                BigDecimal.ZERO, BigDecimal.ONE, LocalDate.now());
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(agricultor));
                when(productoRepository.buscarParaActualizar(20L)).thenReturn(Optional.of(producto));

                assertThrows(EstadoProductoInvalidoException.class,
                                () -> gestionProductoService.actualizarEstado(7L, 20L,
                                                new EstadoProductoRequest(EstadoProducto.DISPONIBLE)));

                verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        void publicarRechazaAgricultorInexistente() {
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.empty());

                PublicarProductoRequest solicitud = new PublicarProductoRequest(
                                "Mango", "Frutas", "Dagua", BigDecimal.TEN, BigDecimal.ONE,
                                LocalDate.now().plusDays(1), null);

                assertThrows(
                                AgricultorNoEncontradoException.class,
                                () -> gestionProductoService.publicar(7L, solicitud));

                verifyNoInteractions(productoRepository);
        }

        @Test
        void publicarRechazaSeleccionarFincaYParcelaAlMismoTiempo() {
                Agricultor agricultor = new Agricultor(
                                new Usuario("ana@example.test", "hash", RolUsuario.AGRICULTOR),
                                "Ana Ruiz", "TEST-1", "Dagua");
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(agricultor));

                PublicarProductoRequest solicitud = new PublicarProductoRequest(
                                "Mango", "Frutas", "Dagua", BigDecimal.TEN, BigDecimal.ONE,
                                LocalDate.now().plusDays(1), 4L, 5L);

                assertThrows(
                                IllegalArgumentException.class,
                                () -> gestionProductoService.publicar(7L, solicitud));

                verifyNoInteractions(productoRepository);
        }

        @Test
        void publicarRechazaMunicipioEnBlancoParaProductoSinFinca() {
                Agricultor agricultor = new Agricultor(
                                new Usuario("ana@example.test", "hash", RolUsuario.AGRICULTOR),
                                "Ana Ruiz", "TEST-1", "Dagua");
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(agricultor));

                PublicarProductoRequest solicitud = new PublicarProductoRequest(
                                "Mango", "Frutas", "   ", BigDecimal.TEN, BigDecimal.ONE,
                                LocalDate.now().plusDays(1), null);

                assertThrows(
                                IllegalArgumentException.class,
                                () -> gestionProductoService.publicar(7L, solicitud));

                verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        void actualizarEstadoRechazaProductoReservado() {
                Agricultor agricultor = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(agricultor, "id", 12L);
                Producto producto = new Producto(
                                agricultor, null, "Mango", "Frutas", "Dagua",
                                BigDecimal.TEN, BigDecimal.ONE, LocalDate.now());

                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(agricultor));
                when(productoRepository.buscarParaActualizar(20L)).thenReturn(Optional.of(producto));

                assertThrows(
                                EstadoProductoInvalidoException.class,
                                () -> gestionProductoService.actualizarEstado(
                                                7L, 20L, new EstadoProductoRequest(EstadoProducto.RESERVADO)));

                verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        void publicarRechazaParcelaQueNoEstaACargoDelAgricultor() {
                ParcelaRepository parcelas = mock(ParcelaRepository.class);
                GestionProductoService servicio = new GestionProductoService(
                                productoRepository, agricultorRepository, parcelas, fincaRepository);

                Agricultor agricultor = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(agricultor, "id", 12L);
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(agricultor));
                when(parcelas.findByIdAndAgricultorResponsableActual_Id(5L, 12L))
                                .thenReturn(Optional.empty());

                PublicarProductoRequest solicitud = new PublicarProductoRequest(
                                "Mango", "Frutas", "Dagua", BigDecimal.TEN, BigDecimal.ONE,
                                LocalDate.now().plusDays(1), null, 5L);

                IllegalArgumentException error = assertThrows(
                                IllegalArgumentException.class, () -> servicio.publicar(7L, solicitud));

                assertEquals("La parcela no existe o no está a tu cargo", error.getMessage());
                verify(parcelas).findByIdAndAgricultorResponsableActual_Id(5L, 12L);
                verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        void rechazaPublicarEnFincaSinParcelasACargo() {
                comprobarFincaSinParcelaUnica(
                                List.of(),
                                "La finca no existe o no tienes parcelas a tu cargo");
        }

        @Test
        void pideElegirParcelaSiHayVariasEnLaFinca() {
                comprobarFincaSinParcelaUnica(
                                List.of(mock(Parcela.class), mock(Parcela.class)),
                                "Selecciona una parcela específica para publicar el producto");
        }

        private void comprobarFincaSinParcelaUnica(List<Parcela> disponibles, String mensajeEsperado) {
                ParcelaRepository parcelas = mock(ParcelaRepository.class);
                GestionProductoService servicio = new GestionProductoService(
                                productoRepository, agricultorRepository, parcelas, fincaRepository);

                Agricultor agricultor = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(agricultor, "id", 12L);
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(agricultor));
                when(parcelas.findByFinca_IdAndAgricultorResponsableActual_IdOrderByCodigoAsc(4L, 12L))
                                .thenReturn(disponibles);

                PublicarProductoRequest solicitud = new PublicarProductoRequest(
                                "Mango", "Frutas", "Dagua", BigDecimal.TEN, BigDecimal.ONE,
                                LocalDate.now().plusDays(1), 4L, null);

                IllegalArgumentException error = assertThrows(
                                IllegalArgumentException.class, () -> servicio.publicar(7L, solicitud));

                assertEquals(mensajeEsperado, error.getMessage());
                verify(productoRepository, never()).save(any(Producto.class));
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = { "   ", " dagua " })
        void publicarEnParcelaUsaElMunicipioDeLaFinca(String municipioEnviado) {
                GestionProductoService servicio = servicioConParcelaEnDagua();
                when(productoRepository.save(any(Producto.class)))
                                .thenAnswer(invocacion -> invocacion.getArgument(0));

                ProductoResponse respuesta = servicio.publicar(7L, solicitudEnParcela(municipioEnviado));

                assertEquals("Dagua", respuesta.municipio());
                verify(productoRepository).save(any(Producto.class));
        }

        @Test
        void publicarEnParcelaRechazaUnMunicipioDistinto() {
                GestionProductoService servicio = servicioConParcelaEnDagua();

                IllegalArgumentException error = assertThrows(
                                IllegalArgumentException.class,
                                () -> servicio.publicar(7L, solicitudEnParcela("Palmira")));

                assertEquals("El municipio debe coincidir con el de la finca", error.getMessage());
                verify(productoRepository, never()).save(any(Producto.class));
        }

        private GestionProductoService servicioConParcelaEnDagua() {
                Agricultor agricultor = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(agricultor, "id", 12L);
                Finca finca = new Finca(agricultor, "El Mango", "Dagua", "Vereda de prueba");
                Parcela parcela = new Parcela(finca, "P-01", agricultor);

                ParcelaRepository parcelas = mock(ParcelaRepository.class);
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(agricultor));
                when(parcelas.findByIdAndAgricultorResponsableActual_Id(5L, 12L))
                                .thenReturn(Optional.of(parcela));

                return new GestionProductoService(
                                productoRepository, agricultorRepository, parcelas, fincaRepository);
        }

        private PublicarProductoRequest solicitudEnParcela(String municipio) {
                return new PublicarProductoRequest(
                                "Mango", "Frutas", municipio, BigDecimal.TEN, BigDecimal.ONE,
                                LocalDate.now().plusDays(1), null, 5L);
        }

        @Test
        void rechazaProductoSinFincaCuandoElMunicipioEsNulo() {
                Agricultor ana = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(ana));

                PublicarProductoRequest solicitud = new PublicarProductoRequest(
                                "Mango", "Frutas", null, BigDecimal.TEN, BigDecimal.ONE,
                                LocalDate.now().plusDays(1), null, null);

                IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                                () -> gestionProductoService.publicar(7L, solicitud));

                assertEquals("Escribe el municipio para un producto sin finca", error.getMessage());
                verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        void rechazaCambiarEstadoDeUnProductoSinAgricultor() {
                Agricultor ana = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                Producto sinTitular = new Producto("Mango", "Frutas", "Dagua", true);
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(ana));
                when(productoRepository.buscarParaActualizar(20L)).thenReturn(Optional.of(sinTitular));

                assertThrows(OfertaNoPropiaException.class,
                                () -> gestionProductoService.actualizarEstado(
                                                7L, 20L, new EstadoProductoRequest(EstadoProducto.PAUSADO)));

                assertEquals(EstadoProducto.DISPONIBLE, sinTitular.getEstado());
                verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        void rechazaReactivarUnaOfertaConCantidadDesconocida() {
                Agricultor ana = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(ana, "id", 12L);
                Producto mango = Producto.sinFinca(
                                ana, "Dagua", "Mango", "Frutas", null, BigDecimal.ONE, LocalDate.now());
                mango.cambiarEstado(EstadoProducto.PAUSADO);

                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(ana));
                when(productoRepository.buscarParaActualizar(20L)).thenReturn(Optional.of(mango));

                assertThrows(EstadoProductoInvalidoException.class,
                                () -> gestionProductoService.actualizarEstado(
                                                7L, 20L, new EstadoProductoRequest(EstadoProducto.DISPONIBLE)));

                assertEquals(EstadoProducto.PAUSADO, mango.getEstado());
                verify(productoRepository, never()).save(any(Producto.class));
        }

        @Test
        void retirarPublicacionOcultaLaOfertaYConservaElRegistro() {
                Agricultor ana = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(ana, "id", 12L);
                Producto mango = Producto.sinFinca(
                                ana, "Dagua", "Mango", "Frutas", BigDecimal.TEN,
                                BigDecimal.ONE, LocalDate.now());
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(ana));
                when(productoRepository.buscarParaActualizar(20L)).thenReturn(Optional.of(mango));
                when(productoRepository.save(mango)).thenReturn(mango);

                gestionProductoService.retirarPublicacion(7L, 20L);

                assertEquals(EstadoProducto.PAUSADO, mango.getEstado());
                assertFalse(mango.isActivo());
                verify(productoRepository).save(mango);
        }

        @Test
        void retirarPublicacionRechazaOfertaDeOtroAgricultor() {
                Agricultor propietaria = new Agricultor("Ana Ruiz", "TEST-1", "Dagua");
                ReflectionTestUtils.setField(propietaria, "id", 12L);
                Agricultor solicitante = new Agricultor("Luis Pérez", "TEST-2", "Palmira");
                ReflectionTestUtils.setField(solicitante, "id", 13L);
                Producto mango = Producto.sinFinca(
                                propietaria, "Dagua", "Mango", "Frutas", BigDecimal.TEN,
                                BigDecimal.ONE, LocalDate.now());
                when(agricultorRepository.findByUsuario_Id(7L)).thenReturn(Optional.of(solicitante));
                when(productoRepository.buscarParaActualizar(20L)).thenReturn(Optional.of(mango));

                assertThrows(OfertaNoPropiaException.class,
                                () -> gestionProductoService.retirarPublicacion(7L, 20L));

                verify(productoRepository, never()).save(any(Producto.class));
        }

}
