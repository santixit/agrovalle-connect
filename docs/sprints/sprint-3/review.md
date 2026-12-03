# Sprint 3 — revisión del incremento de validación

**Actualizado:** 2026-12-01
**Estado:** El PO confirmó el 2026-12-01 que HU-02, HU-06, HU-09 y HU-10 ya estaban aceptadas. La confirmación y la trazabilidad por historia se enlazan en esta matriz. En HU-06 y HU-09 no se informó la fecha original de aceptación; se consigna la fecha en que el PO confirmó el estado al equipo. Este documento no se presenta como acta de una ceremonia celebrada.

## Resultado automatizado disponible

La salida Maven compartida reportó **37 pruebas ejecutadas, 0 fallos, 0 errores, 0 omitidas; `BUILD SUCCESS`** y está en [resultado-maven-2026-11-19.md](evidencias/resultado-maven-2026-11-19.md). La [CI del commit etiquetado](https://github.com/santixit/agrovalle-connect/actions/runs/46507629190) acredita Build/tests/Checkstyle/JaCoCo y el flujo Playwright; también aprobó staging, producción y coincidencia de revisión. La [demo API de staging](evidencias/demo-staging-2026-11-30.md) se completó con estado final `ENTREGADO` y seis eventos. Esto no sustituye una demo en vivo durante la sustentación; la aceptación del PO se registra por separado en la matriz.


## Estado verificado en GitHub Projects

El 2026-12-01 se revisó la vista Backlog del tablero [AgroValle-Kamba](https://github.com/users/santixit/projects/3). Las tarjetas HU-02 (#9), HU-06 (#13), HU-09 (#16) y HU-10 (#7) aparecían en la columna **Done**. Esta comprobación acredita la columna observada en esa fecha; no reemplaza evidencias técnicas faltantes ni la revisión requerida del PR documental.

## Matriz de revisión por historia

| Historia | Pruebas en código / alcance | Resultado técnico disponible | Demo en staging | Decisión funcional del PO |
|---|---|---|---|---|
| HU-02 — publicar cosecha | `AgrovalleConnectApplicationTests` (28/28 en reporte local); métodos de publicación válida, autenticación requerida y fecha pasada. | CI aprobada; [reporte JUnit](../../evidencias/sprint-3/HU-02/junit.md). | `POST /api/v1/productos` respondió 201 con producto sintético; [captura](../../evidencias/sprint-3/HU-02/produccion-postman.png). | **Aceptada**; [registro PO](../../evidencias/sprint-3/HU-02/aceptacion-po.md).
| HU-06 — registrar finca | `FincaRepositoryTests` (2/2) y `AgrovalleConnectApplicationTests` (28/28; incluye `fincaOfertaReservaDespachoTrazabilidadYFavoritos`). | CI aprobada para `644a9cdd`; [resultado JUnit](evidencias/junit-HU-06-2026-11-30.md); no se conservó XML Surefire por método. | Finca sintética en staging; `POST /api/v1/fincas` respondió 201 en producción ([captura y detalle](evidencias/demo-produccion-HU-06-2026-12-01.md)). El GET del listado no quedó evidenciado. | **Aceptada** por confirmación del PO el 2026-12-01; [registro](evidencias/aceptacion-po-HU-06-2026-12-01.md).
| HU-09 — cambiar estado | `GestionProductoServiceTest` (20/20) y `AgrovalleConnectApplicationTests` (28/28; flujo integrado de estado, catálogo y pedido). | CI aprobada para `644a9cdd`; [resultado JUnit](evidencias/junit-HU-09-2026-11-30.md); no se conservó XML Surefire por método. | Staging documentado. En producción, Postman devolvió 200 para `PATCH /api/v1/productos/2/estado`; el filtro de catálogo devolvió `200 []` ([captura segura](evidencias/05-hu09-produccion-catalogo.png)). La captura original del PATCH incluye un nombre personal y no se publica sin censurar. | **Aceptada** por confirmación del PO el 2026-12-01; [registro](evidencias/aceptacion-po-HU-09-2026-12-01.md).
| HU-10 — consultar detalle | `OfertaDetalleResponseTest` (2/2), `CatalogoProductoServiceTest` (5/5) y `AgrovalleConnectApplicationTests` (28/28; escenario integrado verifica detalle, relaciones y privacidad). | CI aprobada para `644a9cdd`; [resultado JUnit HU-10](evidencias/junit-HU-10-2026-11-30.md). | Detalle disponible en staging; en producción `GET /api/v1/productos/1` respondió 200 el 2026-12-01; [captura Postman con Tests 3/3](evidencias/06-hu10-produccion-detalle-postman.jpg), sin mostrar el cuerpo con nombre completo. | **Aceptada** por el PO el 2026-12-01; [registro de decisión](evidencias/aceptacion-po-HU-10-2026-12-01.md). |

## Comparación con el criterio de cierre

| Criterio | Estado al 2026-11-30 | Evidencia que lo cierra |
|---|---|---|
| Pruebas JUnit 5 de la suite seleccionada | **Cumplido según salida compartida** | Maven: 37/37, sin fallos, errores ni omitidas. |
| Checkstyle, JaCoCo y E2E del estado final | **Cumplido** | [Workflow 46507629190](https://github.com/santixit/agrovalle-connect/actions/runs/46507629190), CI aprobada para `644a9cd`. |
| Readiness de staging y producción | **Cumplida** | Workflow confirmó readiness/base/Flyway y servicio UP con la revisión probada. |
| Recorrido técnico por API en staging | **Cumplido** | [Evidencia sintética](evidencias/demo-staging-2026-11-30.md). |
| Demo en vivo en producción | **Parcial** | HU-02: `POST /api/v1/productos` = 201 ([evidencia](../../evidencias/sprint-3/HU-02/produccion-postman.png)). HU-06: `POST /api/v1/fincas` = 201 ([evidencia](evidencias/demo-produccion-HU-06-2026-12-01.md)); falta GET de listado. HU-09: `PATCH` = 200 y filtro = `200 []`; el PATCH original no se publica porque incluye nombre personal. HU-10: `GET /api/v1/productos/1` = 200 ([captura Postman, Tests 3/3](evidencias/06-hu10-produccion-detalle-postman.jpg)). Las cuatro historias fueron aceptadas por el PO; falta completar las evidencias seguras que esta matriz señala. |
| Decisión del PO por cada HU | **Cumplido: HU-02, HU-06, HU-09 y HU-10 aceptadas** | Ver [HU-02](../../evidencias/sprint-3/HU-02/aceptacion-po.md), [HU-06](evidencias/aceptacion-po-HU-06-2026-12-01.md), [HU-09](evidencias/aceptacion-po-HU-09-2026-12-01.md) y [HU-10](evidencias/aceptacion-po-HU-10-2026-12-01.md).

## Conclusión

La evidencia disponible confirma que la suite Maven comunicada y el workflow final pasaron, que staging completó un recorrido API sintético, que producción sirve la revisión etiquetada y que las cuatro HU fueron aceptadas por el PO. El tablero fue verificado el 2026-12-01: las cuatro tarjetas aparecían en Done. Para declarar completos todos los artefactos de demo todavía faltan la evidencia de `GET /api/v1/fincas` (HU-06) y una captura segura del `PATCH` de HU-09. El PR #99 también requiere la revisión independiente configurada en GitHub antes de poder integrarse.

## Referencias

- [Planificación y matriz de pruebas](planning.md)
- [Checklist operativo de cierre](checklist-inicio.md)
- [Backlog BDD](../../requirements/product-backlog-bdd.md)
- [Definition of Done](../../dod.md)
- [`AgrovalleConnectApplicationTests`](../../../src/test/java/co/edu/uniajc/agrovalle/AgrovalleConnectApplicationTests.java)
