# Evidencia de JUnit y demo de producción — HU-02

## Historia

HU-02 — Publicación de cosechas. El criterio de aceptación de la historia está registrado en el Issue #9 del repositorio.

## Evidencia JUnit local

- Clase de prueba: co.edu.uniajc.agrovalle.AgrovalleConnectApplicationTests
- Reporte de Surefire: target/surefire-reports/co.edu.uniajc.agrovalle.AgrovalleConnectApplicationTests.txt
- Resultado reportado: 28 pruebas ejecutadas, 28 aprobadas, 0 fallidas, 0 errores y 0 omitidas.
- Fecha del reporte local: 2026-12-01, según la fecha del archivo consultado.
- Commit exacto de esa ejecución: no quedó registrado en la salida. El HEAD local visto al preparar esta evidencia es d9653a4, pero no se afirma que ese SHA corresponda con certeza al instante de la ejecución.
- Ambiente: local con Maven Surefire. Esta ejecución no es una prueba de producción.

### Métodos JUnit identificados

Los siguientes métodos aparecen en el XML de AgrovalleConnectApplicationTests. El resumen de la clase indica cero fallos, errores y omisiones, por lo que finalizaron aprobados en esa ejecución.

| Método | Resultado | Criterio relacionado |
|---|---|---|
| cuentaAgricultorPuedeAutenticarseYPublicarOferta | Aprobado | Publicación autenticada válida |
| publicacionDeOfertaExigeAutenticacion | Aprobado | Rechazo cuando no se envía autenticación; el test espera 401 |
| explicaPorQueNoAceptaLaFechaPasadaDeUnaCosecha | Aprobado | Rechazo de fecha de cosecha pasada; el test espera 400 |

### Trazabilidad frente a los criterios de HU-02

| Criterio de HU-02 | Evidencia localizada | Estado de evidencia |
|---|---|---|
| Agricultor autenticado con datos válidos publica; se guarda el producto y responde 201 | Método cuentaAgricultorPuedeAutenticarseYPublicarOferta y demo de producción descrita abajo. El log compartido no muestra consulta independiente de persistencia en PostgreSQL. | Parcialmente evidenciado; el endpoint respondió 201 en producción. |
| Token ausente, inválido o vencido responde 401 y no guarda | publicacionDeOfertaExigeAutenticacion evidencia token ausente. En la salida compartida no se identificó prueba específica para token inválido/vencido ni comprobación de no persistencia. | Parcialmente evidenciado; faltan esos casos en la evidencia entregada. |
| Usuario autenticado sin rol autorizado responde 403 | No se identificó un método de prueba de este caso en el resultado compartido. | No acreditado por la evidencia disponible. |
| Campos requeridos ausentes o fecha inválida responden 400 y no persisten datos inválidos | explicaPorQueNoAceptaLaFechaPasadaDeUnaCosecha evidencia fecha pasada. No se identificó en el resultado compartido un caso de campos requeridos ausentes para el producto ni una consulta que confirme que nada se persistió. | Parcialmente evidenciado; faltan esos casos en la evidencia entregada. |

La falta de un método con un nombre evidente no prueba que el caso no exista en ninguna parte del proyecto. Significa que no apareció en los resultados y fragmentos compartidos para esta evidencia; el equipo debe verificarlo en el resto de las pruebas antes de declarar cobertura completa.

## Demo del endpoint en producción

- Fecha observada: 2026-12-01.
- Petición: POST https://agrovalle-connect-produccion.onrender.com/api/v1/productos
- Resultado: HTTP 201 Created.
- Respuesta: el producto sintético Mango DEMO HU-02 fue creado y recibió el identificador 2.
- Captura censurada: produccion-postman.png.
- Nombre completo del agricultor: censurado en la captura guardada para no publicar ese dato personal.
- Commit exacto desplegado en Render: no visible en la captura; pendiente verificarlo en los detalles del despliegue de Render antes de completar ese campo en la aceptación.

La respuesta 201 demuestra que el endpoint aceptó esta solicitud y creó el producto de demostración. No acredita por sí sola todos los casos negativos, una lectura independiente de PostgreSQL ni la aceptación del Product Owner.

## Notas sobre otros reportes

- PedidoWorkflowServiceTest: 11 pruebas ejecutadas, 0 fallidas, 0 errores y 0 omitidas. No se asigna directamente a HU-02 sin verificar sus criterios.
- StagingDatabaseSmokeTest: 1 prueba omitida. No se cuenta como aprobada; el motivo debe revisarse en el XML de Surefire.
- Los reportes completos de Maven están en target/surefire-reports y no se copia esa carpeta completa al repositorio.

## Aceptación de HU-02

- Evidencia local JUnit: disponible; trazabilidad completa con todos los criterios: pendiente de verificar los casos indicados en la tabla.
- Demo del endpoint en producción: realizada, HTTP 201 Created.
- Archivo de captura censurada: incluido junto a este documento.
- SHA exacto del despliegue de producción: pendiente de verificar en Render.
- Decisión explícita del Product Owner: ACEPTADA; comunicada en esta conversación el 2026-12-01. El nombre o usuario del PO no fue indicado explícitamente.
- Estado actual: Aceptada por el PO con las observaciones de cobertura descritas arriba. El PR #97 está integrado en la rama principal y el Issue #9 aparece cerrado como completado desde 2026-12-01. Confirmar aparte el estado de la tarjeta en GitHub Projects; el Issue cerrado no prueba el valor de la columna personalizada.
