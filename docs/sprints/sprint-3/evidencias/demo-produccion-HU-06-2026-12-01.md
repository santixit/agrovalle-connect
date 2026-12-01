# Evidencia de producción — HU-06

**Fecha de la captura:** 2026-12-01  
**Entorno:** API de producción  
**Petición observada:** `POST /api/v1/fincas`  
**Resultado:** `201 Created`

## Evidencia visual

![Postman muestra POST /api/v1/fincas con respuesta 201 Created](01-hu06-finca-produccion-post.png)

La captura muestra la URL de producción, el cuerpo con valores sintéticos (`Finca Demo HU-06`, municipio `Dagua`, dirección `Vereda de prueba`) y la respuesta con ID `2`. No se ve contraseña ni valor de token.

## Alcance comprobado

La petición confirma que el endpoint de producción aceptó el alta y devolvió una finca creada. No demuestra aún la consulta posterior del listado ni constituye por sí sola una presentación completa al cliente.

## Pendiente

- Enviar `GET /api/v1/fincas` con el mismo token y confirmar que la finca aparece en el listado del agricultor.
- Guardar una captura del resultado de ese GET, ocultando el token.
- Después de revisar ambos resultados, registrar la decisión explícita del PO como `Aceptada` o `Requiere cambios`.

