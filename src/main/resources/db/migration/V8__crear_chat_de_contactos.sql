CREATE TABLE mensajes_contacto (
    id BIGSERIAL PRIMARY KEY,
    contacto_id BIGINT NOT NULL REFERENCES contactos (id) ON DELETE CASCADE,
    remitente_id BIGINT NOT NULL REFERENCES usuarios (id),
    contenido VARCHAR(1000) NOT NULL,
    enviado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_mensajes_contacto_fecha
    ON mensajes_contacto (contacto_id, enviado_en, id);

INSERT INTO mensajes_contacto (contacto_id, remitente_id, contenido, enviado_en)
SELECT c.id, comprador.usuario_id, c.mensaje, c.creado_en
FROM contactos c
JOIN compradores comprador ON comprador.id = c.comprador_id;
