# Sprint 3 — revisión del incremento de validación

**Actualizado:** 2026-12-01
**Estado:** CI y evidencias técnicas de Sprint 3 disponibles. El PO comunicó que HU-10 queda **Aceptada** el 2026-12-01; la decisión está registrada en [aceptación PO de HU-10](evidencias/aceptacion-po-HU-10-2026-12-01.md). HU-02, HU-06 y HU-09 siguen sin decisión PO registrada. Este documento no se presenta como acta de una ceremonia celebrada.

## Resultado automatizado disponible

La salida Maven compartida reportó **37 pruebas ejecutadas, 0 fallos, 0 errores, 0 omitidas; `BUILD SUCCESS`** y está en [resultado-maven-2026-11-19.md](evidencias/resultado-maven-2026-11-19.md). La [CI del commit etiquetado](https://github.com/santixit/agrovalle-connect/actions/runs/46507629190) acredita Build/tests/Checkstyle/JaCoCo y el flujo Playwright; también aprobó staging, producción y coincidencia de revisión. La [demo API de staging](evidencias/demo-staging-2026-11-30.md) se completó con estado final `ENTREGADO` y seis eventos. Esto no equivale a la demo en vivo en producción ni a la aceptación del PO.

## Matriz de revisión por historia

| Historia | Pruebas en código / alcance | Resultado técnico disponible | Demo en staging | Decisión funcional del PO |
|---|---|---|---|---|
| HU-02 — publicar cosecha | Pruebas de autenticación, publicación, fecha pasada y escenario integrado; `AgrovalleConnectApplicationTests`. | CI final aprobada; resultado individual por método no publicado. | Cosecha sintética publicada en staging; falta demo en producción. | No registrada; no se declara aceptada. |
| HU-06 — registrar finca | `FincaRepositoryTests` (2/2) y `AgrovalleConnectApplicationTests` (28/28; incluye `fincaOfertaReservaDespachoTrazabilidadYFavoritos`). | CI aprobada para `644a9cdd`; resultado por clase publicado en [evidencia JUnit HU-06](evidencias/junit-HU-06-2026-11-30.md); el workflow no conserva XML Surefire por método. | Finca/parcela sintéticas en staging; en producción, `POST /api/v1/fincas` respondió 201 ([captura y detalle](evidencias/demo-produccion-HU-06-2026-12-01.md)); falta verificar el GET de listado y la demo completa. | Pendiente; no se declara aceptada. |
| HU-09 — cambiar estado | `GestionProductoServiceTest` (20/20; incluye rechazo a otra propiedad y falta de inventario) y `AgrovalleConnectApplicationTests` (28/28; incluye flujo integrado de estado, catálogo y pedido). | CI aprobada para `644a9cdd`; resultado por clase publicado en [evidencia JUnit HU-09](evidencias/junit-HU-09-2026-11-30.md); no se conservó XML Surefire por método. | Staging documentado ([recorrido](evidencias/demo-staging-2026-11-30.md)). En producción, Postman confirmó `PATCH /api/v1/productos/2/estado` = 200 y el filtro `GET /api/v1/productos?municipio=Dagua&categoria=Frutas` = 200 con `[]`; [captura del catálogo](evidencias/05-hu09-produccion-catalogo.png). La captura del PATCH requiere censura antes de publicarse. | Pendiente; no se declara aceptada. |
| HU-10 — consultar detalle | `OfertaDetalleResponseTest` (2/2), `CatalogoProductoServiceTest` (5/5) y `AgrovalleConnectApplicationTests` (28/28; escenario integrado verifica detalle, relaciones y privacidad). | CI aprobada para `644a9cdd`; [resultado JUnit HU-10](evidencias/junit-HU-10-2026-11-30.md). | Detalle disponible en staging; en producción `GET /api/v1/productos/1` respondió 200 el 2026-12-01; [captura Postman con Tests 3/3](evidencias/06-hu10-produccion-detalle-postman.jpg), sin mostrar el cuerpo con nombre completo. | **Aceptada** por el PO el 2026-12-01; [registro de decisión](evidencias/aceptacion-po-HU-10-2026-12-01.md). |

## Comparación con el criterio de cierre

| Criterio | Estado al 2026-11-30 | Evidencia que lo cierra |
|---|---|---|
| Pruebas JUnit 5 de la suite seleccionada | **Cumplido según salida compartida** | Maven: 37/37, sin fallos, errores ni omitidas. |
| Checkstyle, JaCoCo y E2E del estado final | **Cumplido** | [Workflow 46507629190](https://github.com/santixit/agrovalle-connect/actions/runs/46507629190), CI aprobada para `644a9cd`. |
| Readiness de staging y producción | **Cumplida** | Workflow confirmó readiness/base/Flyway y servicio UP con la revisión probada. |
| Recorrido técnico por API en staging | **Cumplido** | [Evidencia sintética](evidencias/demo-staging-2026-11-30.md). |
| Demo en vivo en producción | **Parcial** | HU-06 tiene evidencia de `POST /api/v1/fincas` = 201 con finca sintética ([captura](evidencias/01-hu06-finca-produccion-post.png)); falta el GET del listado. HU-09 tiene `PATCH` = 200 y filtro de catálogo = `[]` ([captura del catálogo](evidencias/05-hu09-produccion-catalogo.png)); falta publicar captura censurada del PATCH. HU-10 respondió `GET /api/v1/productos/1` = 200 ([captura Postman, Tests 3/3](evidencias/06-hu10-produccion-detalle-postman.jpg)) y fue aceptada por el PO el 2026-12-01 ([registro](evidencias/aceptacion-po-HU-10-2026-12-01.md)); no se afirma una demostración en vivo durante la sustentación. |
| Decisión del PO por cada HU | **Parcial: HU-10 aceptada; HU-02, HU-06 y HU-09 pendientes** | HU-10: [decisión registrada el 2026-12-01](evidencias/aceptacion-po-HU-10-2026-12-01.md). Registrar la decisión para las otras historias tras su revisión. |

## Conclusión

La evidencia actual permite afirmar que la suite Maven comunicada y el workflow final pasaron, que staging completó un recorrido API sintético y que producción sirve la revisión etiquetada. HU-10 cuenta con aceptación explícita del PO registrada el 2026-12-01. Sprint 3 todavía no está cerrado: faltan las decisiones PO de HU-02, HU-06 y HU-09 y completar los elementos de demo que la matriz marca como parciales. `Done` en GitHub Projects no sustituye la aceptación de cada historia.

## Referencias

- [Planificación y matriz de pruebas](planning.md)
- [Checklist operativo de cierre](checklist-inicio.md)
- [Backlog BDD](../../requirements/product-backlog-bdd.md)
- [Definition of Done](../../dod.md)
- [`AgrovalleConnectApplicationTests`](../../../src/test/java/co/edu/uniajc/agrovalle/AgrovalleConnectApplicationTests.java)
