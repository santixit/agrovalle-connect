package co.edu.uniajc.agrovalle.service;

import co.edu.uniajc.agrovalle.api.dto.ContactoRequest;
import co.edu.uniajc.agrovalle.api.dto.ContactoResponse;
import co.edu.uniajc.agrovalle.api.dto.ConversacionContactoResponse;
import co.edu.uniajc.agrovalle.api.dto.MensajeChatRequest;
import co.edu.uniajc.agrovalle.api.dto.MensajeChatResponse;
import co.edu.uniajc.agrovalle.domain.Comprador;
import co.edu.uniajc.agrovalle.domain.Contacto;
import co.edu.uniajc.agrovalle.domain.ContactoRegistradoEvent;
import co.edu.uniajc.agrovalle.domain.MensajeContacto;
import co.edu.uniajc.agrovalle.domain.Producto;
import co.edu.uniajc.agrovalle.domain.Usuario;
import co.edu.uniajc.agrovalle.repository.CompradorRepository;
import co.edu.uniajc.agrovalle.repository.ContactoRepository;
import co.edu.uniajc.agrovalle.repository.MensajeContactoRepository;
import co.edu.uniajc.agrovalle.repository.ProductoRepository;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestiona el contacto inicial sobre una oferta y el intercambio de mensajes entre participantes.
 */
@Service
public class ContactoService {
  private final CompradorRepository compradorRepository;
  private final ProductoRepository productoRepository;
  private final ContactoRepository contactoRepository;
  private final MensajeContactoRepository mensajeRepository;
  private final ApplicationEventPublisher eventPublisher;

  /** Reúne los repositorios de ofertas, participantes y mensajes con la publicación de eventos. */
  public ContactoService(CompradorRepository compradorRepository,
      ProductoRepository productoRepository, ContactoRepository contactoRepository,
      MensajeContactoRepository mensajeRepository, ApplicationEventPublisher eventPublisher) {
    this.compradorRepository = compradorRepository;
    this.productoRepository = productoRepository;
    this.contactoRepository = contactoRepository;
    this.mensajeRepository = mensajeRepository;
    this.eventPublisher = eventPublisher;
  }

  /** Abre una conversación sobre una oferta activa y guarda el primer mensaje del comprador. */
  @Transactional
  public ContactoResponse contactar(Long usuarioId, ContactoRequest request) {
    Comprador comprador = compradorRepository.findByUsuario_Id(usuarioId)
        .orElseThrow(CompradorNoEncontradoException::new);
    Producto producto = productoRepository.findById(request.productoId())
        .filter(Producto::isActivo).orElseThrow(
            () -> new ProductoNoEncontradoException(request.productoId()));
    if (producto.getAgricultor() == null) {
      throw new IllegalStateException("La oferta no tiene un agricultor asociado");
    }
    Contacto guardado = contactoRepository.save(new Contacto(comprador,
        producto.getAgricultor(), producto, request.mensaje().trim()));
    mensajeRepository.save(new MensajeContacto(guardado, comprador.getUsuario(),
        request.mensaje().trim()));
    if (producto.getAgricultor().getUsuario() != null) {
      eventPublisher.publishEvent(new ContactoRegistradoEvent(
          producto.getAgricultor().getUsuario().getId(), guardado.getId(), producto.getNombre()));
    }
    return ContactoResponse.from(guardado);
  }

  /** Obtiene las conversaciones del usuario en el rol de agricultor o comprador. */
  @Transactional(readOnly = true)
  public List<ConversacionContactoResponse> listarMios(Long usuarioId) {
    List<Contacto> contactos = contactoRepository
        .findByAgricultor_Usuario_IdOrderByCreadoEnDesc(usuarioId);
    if (contactos.isEmpty()) {
      contactos = contactoRepository.findByComprador_Usuario_IdOrderByCreadoEnDesc(usuarioId);
    }
    return contactos.stream().map(ConversacionContactoResponse::from).toList();
  }

  /** Comprueba la participación del usuario y devuelve los mensajes en orden de envío. */
  @Transactional
  public List<MensajeChatResponse> listarMensajes(Long usuarioId, Long contactoId) {
    Contacto contacto = obtenerContactoParticipante(usuarioId, contactoId);
    return mensajeRepository.findByContacto_IdOrderByEnviadoEnAscIdAsc(contacto.getId())
        .stream().map(MensajeChatResponse::from).toList();
  }

  /** Guarda un mensaje en la conversación después de identificar al remitente como participante. */
  @Transactional
  public MensajeChatResponse enviarMensaje(Long usuarioId, Long contactoId,
      MensajeChatRequest request) {
    Contacto contacto = obtenerContactoParticipante(usuarioId, contactoId);
    Usuario remitente = contacto.getComprador().getUsuario().getId().equals(usuarioId)
        ? contacto.getComprador().getUsuario() : contacto.getAgricultor().getUsuario();
    if (remitente == null) {
      throw new ContactoNoEncontradoException(contactoId);
    }
    MensajeContacto mensaje = mensajeRepository.save(new MensajeContacto(contacto, remitente,
        request.mensaje().trim()));
    return MensajeChatResponse.from(mensaje);
  }

  private Contacto obtenerContactoParticipante(Long usuarioId, Long contactoId) {
    return contactoRepository.findById(contactoId)
        .filter(item -> usuarioId.equals(item.getComprador().getUsuario().getId())
            || item.getAgricultor().getUsuario() != null
                && usuarioId.equals(item.getAgricultor().getUsuario().getId()))
        .orElseThrow(() -> new ContactoNoEncontradoException(contactoId));
  }
}
