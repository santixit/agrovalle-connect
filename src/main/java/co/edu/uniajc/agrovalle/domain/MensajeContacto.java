package co.edu.uniajc.agrovalle.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** A message exchanged by the buyer and farmer in a contact conversation. */
@Entity
@Table(name = "mensajes_contacto")
public class MensajeContacto {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "contacto_id", nullable = false)
  private Contacto contacto;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "remitente_id", nullable = false)
  private Usuario remitente;

  @Column(nullable = false, length = 1000)
  private String contenido;

  @Column(name = "enviado_en", nullable = false)
  private LocalDateTime enviadoEn = LocalDateTime.now();

  protected MensajeContacto() { }

  /** Asocia el contenido de un mensaje con su conversación y su remitente. */
  public MensajeContacto(Contacto contacto, Usuario remitente, String contenido) {
    this.contacto = contacto;
    this.remitente = remitente;
    this.contenido = contenido;
  }

  public Long getId() {
    return id;
  }

  public Usuario getRemitente() {
    return remitente;
  }

  public String getContenido() {
    return contenido;
  }

  public LocalDateTime getEnviadoEn() {
    return enviadoEn;
  }
}
