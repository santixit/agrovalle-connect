# Checklist de cierre — Sprint 3

**Actualizado:** 2026-12-01. Los estados describen evidencia disponible y no reconstruyen una reunión.

## Estado por criterio

| Criterio | Estado | Evidencia / próximo paso |
|---|---|---|
| Alcance HU-02, HU-06, HU-09 y HU-10 | Definido | Selección explícita del usuario; ver [planificación](planning.md). |
| Pruebas automatizadas seleccionadas | Cumplido según resultado comunicado | Maven: `BUILD SUCCESS`, 37 pruebas, 0 fallos, 0 errores, 0 omitidas. Revisar el reporte Surefire para detalle por método. |
| Mapeo BDD ↔ JUnit por HU | **Documentado para las cuatro HU** | [HU-02](../../evidencias/sprint-3/HU-02/junit.md), [HU-06](evidencias/junit-HU-06-2026-11-30.md), [HU-09](evidencias/junit-HU-09-2026-11-30.md) y [HU-10](evidencias/junit-HU-10-2026-11-30.md). CI conserva el resumen por clase; no subió XML Surefire por método.
| Checkstyle / JaCoCo / E2E para el commit que se presentará | **Cumplido** | [Workflow 46507629190](https://github.com/santixit/agrovalle-connect/actions/runs/46507629190): build, tests, Checkstyle, JaCoCo y Playwright pasaron para `644a9cd`. |
| Readiness de staging y producción | **Cumplida** | El workflow confirmó staging/base/Flyway y servicio UP en producción para el commit probado. |
| Demo técnica por API en staging con datos sintéticos | **Cumplida** | [Recorrido registrado](evidencias/demo-staging-2026-11-30.md); el comprador vio `ENTREGADO` con seis eventos. |
| Demo en vivo en producción durante la sustentación | **Parcial** | HU-02: `POST /api/v1/productos` = 201 ([captura](../../evidencias/sprint-3/HU-02/produccion-postman.png)). HU-06: `POST /api/v1/fincas` = 201 ([registro](evidencias/demo-produccion-HU-06-2026-12-01.md)); falta `GET /api/v1/fincas`. HU-09: `PATCH` = 200 y filtro = `200 []`; la captura PATCH contiene un nombre personal y debe censurarse antes de subirse. HU-10: `GET /api/v1/productos/1` = 200 ([captura Postman, Tests 3/3](evidencias/06-hu10-produccion-detalle-postman.jpg)). Aceptación PO de las cuatro HU registrada.
| Aceptación del PO por HU | **Cumplida: las cuatro HU están aceptadas** | [HU-02](../../evidencias/sprint-3/HU-02/aceptacion-po.md), [HU-06](evidencias/aceptacion-po-HU-06-2026-12-01.md), [HU-09](evidencias/aceptacion-po-HU-09-2026-12-01.md), [HU-10](evidencias/aceptacion-po-HU-10-2026-12-01.md). En HU-06/HU-09 la fecha original no se indicó; se conserva la confirmación del PO del 2026-12-01.
| Sincronización de Issues y tablero | **Verificada el 2026-12-01; PR documental pendiente de revisión** | Issues #7, #9, #13 y #16 están cerrados. La vista Backlog de [AgroValle-Kamba](https://github.com/users/santixit/projects/3) mostró HU-02 (#9), HU-06 (#13), HU-09 (#16) y HU-10 (#7) en `Done`. El PR #99 sigue abierto y requiere la revisión independiente configurada. |

## Evidencia Maven comunicada

```text
Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

El fragmento es la transcripción local compartida por el usuario y está conservada en [resultado-maven-2026-11-19.md](evidencias/resultado-maven-2026-11-19.md). El log completo de esa ejecución no se conserva; la evidencia de CI independiente está enlazada en la matriz superior.

## Decisión actual por historia

| HU | Resultado JUnit agregado | Demo | Aceptación PO | Estado que puede afirmarse |
|---|---|---|---|---|
| HU-02 | `AgrovalleConnectApplicationTests` 28/28; [reporte JUnit](../../evidencias/sprint-3/HU-02/junit.md) | `POST /api/v1/productos` = 201; [captura](../../evidencias/sprint-3/HU-02/produccion-postman.png) | [Decisión PO](../../evidencias/sprint-3/HU-02/aceptacion-po.md) | Aceptada; conserva límites de evidencia listados en su registro |
| HU-06 | `FincaRepositoryTests` 2/2 y `AgrovalleConnectApplicationTests` 28/28; [resultado JUnit](evidencias/junit-HU-06-2026-11-30.md) | Staging documentado; `POST` = 201; falta GET de listado | [Aceptada por PO](evidencias/aceptacion-po-HU-06-2026-12-01.md) | Aceptada; GET de demo aún no documentado |
| HU-09 | `GestionProductoServiceTest` 20/20 y `AgrovalleConnectApplicationTests` 28/28; [resultado JUnit](evidencias/junit-HU-09-2026-11-30.md) | Staging documentado; PATCH = 200 y filtro = `200 []`; captura original PATCH debe censurarse | [Aceptada por PO](evidencias/aceptacion-po-HU-09-2026-12-01.md) | Aceptada; evidencia PATCH segura aún pendiente |
| HU-10 | `OfertaDetalleResponseTest` 2/2, `CatalogoProductoServiceTest` 5/5 y `AgrovalleConnectApplicationTests` 28/28; [informe JUnit](evidencias/junit-HU-10-2026-11-30.md) | Detalle disponible en staging; producción devolvió 200 para `GET /api/v1/productos/1`; captura Postman enlazada (Tests 3/3) | **Aceptada** por el PO el 2026-12-01; [registro](evidencias/aceptacion-po-HU-10-2026-12-01.md) | HU-10 aceptada; nombre completo del PO no indicado en el registro |

## Criterio para declarar cerrado el sprint

El PO confirmó que las cuatro HU están aceptadas y el tablero fue comprobado el 2026-12-01 con las cuatro tarjetas en `Done`. La CI del commit `e4c8aeb` pasó (run 219). Sprint 3 todavía no tiene todos los artefactos técnicos de demo: falta guardar la respuesta del `GET /api/v1/fincas` de HU-06 y una captura del PATCH de HU-09 que no exponga datos personales. Además, el PR #99 continúa pendiente de la revisión independiente exigida por GitHub.
