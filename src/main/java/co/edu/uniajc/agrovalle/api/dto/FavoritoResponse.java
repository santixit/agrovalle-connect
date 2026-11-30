package co.edu.uniajc.agrovalle.api.dto;

import co.edu.uniajc.agrovalle.domain.Favorito;
import java.time.LocalDateTime;

/** Oferta guardada por un comprador y fecha en que la agregó a favoritos. */
public record FavoritoResponse(Long productoId, String nombre, String categoria,
    String municipio, LocalDateTime creadoEn) {
  /** Combina los datos del producto con la fecha en que se guardó como favorito. */
  public static FavoritoResponse from(Favorito favorito) {
    return new FavoritoResponse(favorito.getProducto().getId(), favorito.getProducto().getNombre(),
        favorito.getProducto().getCategoria(), favorito.getProducto().getMunicipio(),
        favorito.getCreadoEn());
  }
}
