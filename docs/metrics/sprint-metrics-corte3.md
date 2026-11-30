# Métricas ágiles y calidad — Tercer corte

**Actualizado:** 2026-11-30
**Revisión verificada:** `644a9cdd758e9faa7a2ac8ca5c9461920f967838` (`v3.0.0-final`)

Este reporte distingue mediciones verificables de métricas para las que no se guardó evidencia suficiente. Las cifras del PDF de laboratorio son ejemplos; no se usan como mediciones del equipo.

## Fuentes

- [Tablero Agrovalle-Kamba](https://github.com/users/santixit/projects/3/views/1) y [Burn-up histórico](https://github.com/users/santixit/projects/3/insights?period=max), filtro `is:issue`.
- [Snapshots reproducibles](../evidencias/kanban-snapshots-sesion7.csv) y [lectura del Burn-up](../evidencias/kanban-burnup-sesion7.md).
- [Workflow de CI, staging y producción](https://github.com/santixit/agrovalle-connect/actions/runs/46507629190), incluido el artefacto JaCoCo del commit evaluado.
- [Tag v3.0.0-final](https://github.com/santixit/agrovalle-connect/tree/v3.0.0-final) y [commit etiquetado](https://github.com/santixit/agrovalle-connect/commit/644a9cdd758e9faa7a2ac8ca5c9461920f967838).
- [Ejecución de la demo técnica en staging](../sprints/sprint-3/evidencias/demo-staging-2026-11-30.md).

## 1. Velocity

La vista del proyecto identifica `Sprint_1` como el periodo 24-sep a 07-oct. Sus tres historias tienen estimaciones guardadas en el tablero: HU-01 = 5 SP, HU-04 = 3 SP y HU-07 = 2 SP. Las tres están cerradas y en `Done`; los issues registran cierres el 30-sep o 01-oct, dentro del periodo. Por tanto, para este sprint sí se puede comparar el alcance planificado con lo completado:

| Sprint | Periodo del tablero | Comprometidos | Completados en Done | Cumplimiento observado |
|---|---|---:|---:|---:|
| Sprint 1 | 24-sep–07-oct 2026 | 10 SP | 10 SP | 100 % |
| Sprint 2 | Sin suma comprometida registrada | — | — | No calculable |
| Sprint 3 | Iteración de validación, sin compromiso formal | — | — | No calculable |

El resultado de Sprint 1 es un solo punto histórico; no se presenta como promedio de velocidad ni como pronóstico. No hay registro verificable suficiente de SP comprometidos y completados para los otros sprints.

![Velocity del Sprint 1: 10 SP comprometidos y 10 completados](velocity-corte3.svg)

## 2. Burndown

No se conservó el alcance inicial en SP ni la serie diaria de puntos restantes. El Burn-up de GitHub cuenta issues abiertos/completados, no SP restantes; por eso no se convierte en un burndown ni se fabrica una curva ideal.

## 3. CFD parcial y WIP

Los conteos disponibles permiten dibujar una **CFD parcial de snapshots** con tres observaciones. No es una serie diaria ni permite atribuir los cambios entre fechas a movimientos específicos.

![CFD parcial de snapshots del tablero](cfd-snapshots-corte3.svg)

| Fecha observada | Product Backlog | Sprint Backlog | In Progress | Code Review / Testing | Done | Total |
|---|---:|---:|---:|---:|---:|---:|
| 2026-10-17 | 16 | 0 | 0 | 2 | 12 | 30 |
| 2026-10-19 | 17 | 0 | 0 | 2 | 12 | 31 |
| 2026-11-30 | 0 | 0 | 0 | 0 | 35 | 35 |

El punto del 30-nov se observó en la vista Backlog del tablero: 35 tarjetas Done y las demás columnas en 0. Los dos puntos de octubre provienen de los registros conservados; el del 17-oct no tiene captura original. Como son snapshots aislados, la gráfica solo compara WIP en esas fechas: no reconstruye el flujo diario ni los motivos de cada cambio.

## 4. Lead Time y Cycle Time

No se capturaron por tarjeta la fecha de entrada a Backlog, el primer movimiento a In Progress, el cumplimiento del DoD y el despliegue. No se reportan medianas ni rangos. Las fechas de creación/cierre del issue no sustituyen automáticamente las transiciones ni la puesta en producción.

- **Lead Time:** entrada verificable al backlog hasta despliegue/operación.
- **Cycle Time:** primer paso a trabajo activo hasta cumplir DoD y llegar a Done.

## 5. Throughput y Burn-up de GitHub

El Burn-up del filtro `is:issue` muestra 68 puntos diarios desde el 24-sep al 30-nov. El último punto, observado el 30-nov, registra **0 Open y 35 Completed**. La serie marca 4 completados el 30-sep, 12 el 01-oct, 14 el 29-oct y 35 el 05-nov; permanece en 35 hasta el 30-nov. Son conteos del gráfico del proyecto, no SP ni un CFD. La subida de 14 a 35 entre el 04 y 05-nov es visible, pero la gráfica no identifica por sí sola las tarjetas ni la causa del cambio.

El total de 35 corresponde a la vista filtrada actual del tablero. No se usa como throughput por sprint, porque no hay una definición de alcance y un registro completo de cierres por periodo para todos los issues.

## 6. JaCoCo en la revisión final

El artefacto JaCoCo adjunto al workflow de CI del commit etiquetado informa:

| Medida | Cubierto | Total | Resultado |
|---|---:|---:|---:|
| Instrucciones | 5.787 | 6.069 | 95,4 % |
| Ramas | 298 | 306 | 97,4 % |
| Líneas | 1.249 | 1.294 | 96,5 % |

La CI del commit `644a9cd` aprobó build, pruebas, Checkstyle, JaCoCo y el flujo crítico de Playwright. El mismo workflow verificó staging y que producción respondiera `UP` con la revisión exacta. Los porcentajes anteriores pertenecen al artefacto de esa ejecución, no a la medición antigua del segundo corte.

## 7. Demo técnica y estado de entrega

El 30-nov se recorrió la API pública de staging con una cuenta y datos sintéticos: login de agricultor, finca y cosecha, detalle público, consulta por municipio/categoría, login de comprador, reserva, confirmación, preparación, despacho programado, En ruta, Entregada, trazabilidad y precio regional. El comprador terminó viendo `ENTREGADO` y seis eventos. La evidencia precisa el alcance y sus límites.

Esta verificación automatizada con llamadas HTTP **no equivale a la sustentación en vivo de 15 minutos** que pide la guía del curso. La presentación debe ejecutar el flujo en producción con la URL real y el equipo debe responder el quiz/preguntas; no se cargaron datos sintéticos en producción.

## Resumen de cumplimiento

| Requisito | Estado comprobable al 2026-11-30 |
|---|---|
| Tag `v3.0.0-final` | Publicado y apunta al commit probado `644a9cd`. |
| Velocity | 10/10 SP en Sprint 1; los otros sprints no tienen datos suficientes. |
| Burndown | No calculable con los registros actuales. |
| CFD | Comparación parcial de tres snapshots, no historial continuo. |
| Lead/Cycle Time | No calculables por falta de eventos por tarjeta. |
| JaCoCo final | 95,4 % instrucciones; 97,4 % ramas. |
| CI/CD y disponibilidad | CI, staging y producción aprobados para la revisión etiquetada. |
| Recorrido funcional | Verificado por API en staging con datos sintéticos. |
| Sustentación en vivo y quiz | Aún deben realizarse en la sesión evaluativa. |

Para nuevas iteraciones, registrar SP y alcance al inicio, puntos restantes cada día, y fechas de transición por tarjeta. El procedimiento está en [captura-de-metricas.md](captura-de-metricas.md).
