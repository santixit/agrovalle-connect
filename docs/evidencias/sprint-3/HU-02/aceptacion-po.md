# Registro de aceptación del Product Owner — HU-02

- Historia: HU-02 — Publicación de cosechas.
- Decisión: ACEPTADA.
- Fecha de la decisión: 2026-12-01.
- PO que comunicó la decisión: persona usuaria que respondió “Aceptada” en esta conversación; nombre/usuario no indicado explícitamente.
- Evidencia JUnit: junit.md.
- Evidencia de producción: produccion-postman.png; POST /api/v1/productos respondió HTTP 201 Created.
- Commit de evidencia: dff89881b2ba951a4a79de55f6cc59b3e06e1757.
- SHA exacto del commit desplegado en Render: pendiente de confirmar; no aparece en la captura de Postman.

## Criterios considerados

- Publicación autenticada con datos válidos: prueba JUnit identificada y demo en producción con respuesta 201.
- Token ausente: prueba JUnit identificada; respuesta 401 esperada.
- Fecha de cosecha pasada: prueba JUnit identificada; respuesta 400 esperada.
- La evidencia compartida no identifica pruebas específicas para token inválido/vencido, rol no autorizado (403), campos obligatorios del producto ausentes ni consulta independiente que confirme que los casos rechazados no persistieron datos. Estas observaciones se conservaron para seguimiento; no se presentan como pruebas aprobadas.

## Estado de integración

El PO aceptó la historia. El PR #97 está integrado en la rama principal y el Issue #9 aparece cerrado como completado desde 2026-12-01. El 2026-12-01 se comprobó que la tarjeta HU-02 (#9) aparece en `Done` en [GitHub Projects](https://github.com/users/santixit/projects/3). El SHA exacto desplegado en Render y algunos casos negativos siguen descritos como límites de evidencia.
