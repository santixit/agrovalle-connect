# Checklist de cierre — Sprint 3

**Actualizado:** 2026-12-01. Los estados describen evidencia disponible y no reconstruyen una reunión.

## Estado por criterio

| Criterio | Estado | Evidencia / próximo paso |
|---|---|---|
| Alcance HU-02, HU-06, HU-09 y HU-10 | Definido | Selección explícita del usuario; ver [planificación](planning.md). |
| Pruebas automatizadas seleccionadas | Cumplido según resultado comunicado | Maven: `BUILD SUCCESS`, 37 pruebas, 0 fallos, 0 errores, 0 omitidas. Revisar el reporte Surefire para detalle por método. |
| Mapeo BDD ↔ JUnit por HU | Parcial: HU-06, HU-09 y HU-10 tienen resultados por clase publicados; falta HU-02. | Ver [JUnit HU-06](evidencias/junit-HU-06-2026-11-30.md), [JUnit HU-09](evidencias/junit-HU-09-2026-11-30.md) y [JUnit HU-10](evidencias/junit-HU-10-2026-11-30.md). CI conserva el resumen en logs y artefacto JaCoCo, no XML Surefire. |
| Checkstyle / JaCoCo / E2E para el commit que se presentará | **Cumplido** | [Workflow 46507629190](https://github.com/santixit/agrovalle-connect/actions/runs/46507629190): build, tests, Checkstyle, JaCoCo y Playwright pasaron para `644a9cd`. |
| Readiness de staging y producción | **Cumplida** | El workflow confirmó staging/base/Flyway y servicio UP en producción para el commit probado. |
| Demo técnica por API en staging con datos sintéticos | **Cumplida** | [Recorrido registrado](evidencias/demo-staging-2026-11-30.md); el comprador vio `ENTREGADO` con seis eventos. |
| Demo en vivo en producción durante la sustentación | **Parcial** | HU-06: `POST /api/v1/fincas` respondió 201 ([evidencia](evidencias/demo-produccion-HU-06-2026-12-01.md)); falta `GET /api/v1/fincas`. HU-09: `PATCH` 200 y filtro del catálogo vacío ([evidencia](evidencias/05-hu09-produccion-catalogo.png)). HU-10: `GET /api/v1/productos/1` respondió 200 ([captura Postman, Tests 3/3](evidencias/06-hu10-produccion-detalle-postman.jpg)) y cuenta con aceptación del PO ([registro](evidencias/aceptacion-po-HU-10-2026-12-01.md)); no se documenta una sustentación en vivo. |
| Aceptación del PO por HU | Parcial: HU-10 aceptada; HU-02, HU-06 y HU-09 pendientes | HU-10: [registro de aceptación del 2026-12-01](evidencias/aceptacion-po-HU-10-2026-12-01.md). Registrar las decisiones de las demás historias tras su revisión. |
| Sincronización tablero / review / DoD | Parcial | La aceptación de HU-10 ya está registrada en el Issue #7 y en la matriz. Verificar que el campo del Project board siga en `Done`; falta sincronizar las otras historias después de sus decisiones PO. |

## Evidencia Maven comunicada

```text
Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

El fragmento es la transcripción local compartida por el usuario y está conservada en [resultado-maven-2026-11-19.md](evidencias/resultado-maven-2026-11-19.md). El log completo de esa ejecución no se conserva; la evidencia de CI independiente está enlazada en la matriz superior.

## Decisión actual por historia

| HU | Resultado JUnit agregado | Demo | Aceptación PO | Estado que puede afirmarse |
|---|---|---|---|---|
| HU-02 | CI aprobada; resultado individual no publicado | API de cosecha en staging; falta demo en producción | No registrada | Aceptación funcional no acreditada |
| HU-06 | `FincaRepositoryTests` 2/2 y `AgrovalleConnectApplicationTests` 28/28; [resultado JUnit](evidencias/junit-HU-06-2026-11-30.md) | Staging documentado; `POST` de finca en producción = 201; falta GET de listado y demo completa | No registrada; pendiente tras la demo | Aceptación del PO pendiente |
| HU-09 | `GestionProductoServiceTest` 20/20 y `AgrovalleConnectApplicationTests` 28/28; [resultado JUnit](evidencias/junit-HU-09-2026-11-30.md) | Cambio de estado, catálogo y pedido verificados en staging; demo en producción pendiente | No registrada | Aceptación del PO pendiente |
| HU-10 | `OfertaDetalleResponseTest` 2/2, `CatalogoProductoServiceTest` 5/5 y `AgrovalleConnectApplicationTests` 28/28; [informe JUnit](evidencias/junit-HU-10-2026-11-30.md) | Detalle disponible en staging; producción devolvió 200 para `GET /api/v1/productos/1`; captura Postman enlazada (Tests 3/3) | **Aceptada** por el PO el 2026-12-01; [registro](evidencias/aceptacion-po-HU-10-2026-12-01.md) | HU-10 aceptada; nombre completo del PO no indicado en el registro |

## Criterio para declarar cerrado el sprint

El cierre documental procede cuando CI del commit final pasa, la demo en vivo en producción tiene evidencia segura, el PO decide cada HU y el tablero refleja la misma decisión. HU-10 ya tiene decisión aceptada; HU-02, HU-06 y HU-09 siguen pendientes, por lo que Sprint 3 permanece **en validación**.
