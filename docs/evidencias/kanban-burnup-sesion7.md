# Lectura del Burn-up de GitHub Projects

**Fecha de consulta:** 2026-11-30
**Fuente:** [Insights del proyecto Agrovalle-Kamba](https://github.com/users/santixit/projects/3/insights?period=max), filtro `is:issue`, periodo `Max`.
**Tipo de evidencia:** serie diaria que GitHub Insights expone en el árbol accesible del gráfico. No se obtuvo exportación descargable del proyecto.

## Valores observados

El gráfico entrega 68 puntos diarios del 24-sep al 30-nov-2026, en dos series de conteo de issues:

| Fecha | Open | Completed | Nota |
|---|---:|---:|---|
| 2026-09-24 | 16 | 0 | Primer punto observado. |
| 2026-09-25 | 21 | 0 | Aumenta el conjunto abierto. |
| 2026-09-30 | 17 | 4 | Primera subida de Completed visible. |
| 2026-10-01 | 18 | 12 | Segunda subida de Completed visible. |
| 2026-10-02–2026-10-28 | 18 | 12 | Ambas series permanecen estables en esos puntos. |
| 2026-10-29 | 21 | 14 | Cambio visible en ambas series. |
| 2026-10-30–2026-11-04 | 21 | 14 | Ambas series permanecen estables. |
| 2026-11-05 | 0 | 35 | Salto final de Completed; el gráfico no identifica por sí solo la causa. |
| 2026-11-06–2026-11-30 | 0 | 35 | Ambas series permanecen estables. |

Insights mostraba 35 issues coincidentes en la vista, consistente con el último punto `0 Open + 35 Completed`. El incremento del 04 al 05-nov es una señal visible, pero no demuestra por sí solo qué tarjetas cambiaron ni si el cambio fue una operación en lote.

## Interpretación y límites

- La serie sí respalda un Burn-up de conteos de issues. No contiene Story Points y no sirve como Burndown de puntos restantes.
- Los incrementos de `Completed` se pueden leer como conteo acumulado del gráfico, pero no se atribuyen automáticamente a un sprint ni se convierten en velocity.
- No es una CFD: no desglosa simultáneamente Backlog, To Do, In Progress, Review y Done.
- El gráfico no da fechas por tarjeta para primer In Progress, DoD o despliegue; Lead Time y Cycle Time siguen sin calcularse.
- La vista histórica fue inspeccionada el 30-nov-2026; no se archivó una exportación original de GitHub. Los valores se registran como observación de interfaz, no como exportación certificada.

Para la comparación de estados entre fechas, consultar los snapshots de [kanban-snapshots-sesion7.csv](kanban-snapshots-sesion7.csv) y el gráfico parcial de [CFD](../metrics/cfd-snapshots-corte3.svg). La lectura Burn-up complementa esas fotos y no sustituye el historial por estado.
