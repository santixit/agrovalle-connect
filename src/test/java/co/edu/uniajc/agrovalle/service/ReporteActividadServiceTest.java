package co.edu.uniajc.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import co.edu.uniajc.agrovalle.repository.ContactoRepository;
import co.edu.uniajc.agrovalle.repository.ProductoRepository;
import co.edu.uniajc.agrovalle.repository.UsuarioRepository;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReporteActividadServiceTest {

    @Test
    void rechazaRangoInvertidoAntesDeConsultarLaBaseDeDatos() {
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        ProductoRepository productos = mock(ProductoRepository.class);
        ContactoRepository contactos = mock(ContactoRepository.class);
        ReporteActividadService servicio = new ReporteActividadService(usuarios, productos, contactos);

        LocalDate desde = LocalDate.of(2026, 11, 28);
        LocalDate hasta = LocalDate.of(2026, 11, 27);

        assertThrows(RangoFechasInvalidoException.class,
                () -> servicio.generar(desde, hasta));

        verifyNoInteractions(usuarios, productos, contactos);
    }
}
