package co.edu.uniajc.agrovalle.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.uniajc.agrovalle.domain.Comprador;
import co.edu.uniajc.agrovalle.domain.Favorito;
import co.edu.uniajc.agrovalle.domain.Producto;
import co.edu.uniajc.agrovalle.repository.CompradorRepository;
import co.edu.uniajc.agrovalle.repository.FavoritoRepository;
import co.edu.uniajc.agrovalle.repository.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FavoritoServiceTest {

  private final CompradorRepository compradores = mock(CompradorRepository.class);
  private final ProductoRepository productos = mock(ProductoRepository.class);
  private final FavoritoRepository favoritos = mock(FavoritoRepository.class);
  private final FavoritoService servicio = new FavoritoService(compradores, productos, favoritos);

  @BeforeEach
  void prepararCompradorYProductoActivo() {
    Comprador comprador = mock(Comprador.class);
    when(comprador.getId()).thenReturn(12L);
    when(compradores.findByUsuario_Id(7L)).thenReturn(Optional.of(comprador));

    Producto mango = new Producto("Mango", "Frutas", "Dagua", true);
    when(productos.findById(20L)).thenReturn(Optional.of(mango));
  }

  @Test
  void guardaElFavoritoCuandoEsNuevo() {
    when(favoritos.existsByComprador_IdAndProducto_Id(12L, 20L)).thenReturn(false);

    servicio.agregar(7L, 20L);

    verify(favoritos).existsByComprador_IdAndProducto_Id(12L, 20L);
    verify(favoritos).save(any(Favorito.class));
  }

  @Test
  void evitaDuplicarUnFavoritoExistente() {
    when(favoritos.existsByComprador_IdAndProducto_Id(12L, 20L)).thenReturn(true);

    servicio.agregar(7L, 20L);

    verify(favoritos).existsByComprador_IdAndProducto_Id(12L, 20L);
    verify(favoritos, never()).save(any(Favorito.class));
  }
}