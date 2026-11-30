# Decisiones de arquitectura

El ADR-006 registra el alcance del prototipo en noviembre y el ADR-007 describe el despliegue académico del tercer corte.

| ADR | Decisión | Estado registrado |
|---|---|---|
| [ADR-001 Arquitectura inicial](ADR-001-arquitectura-inicial.md) | Organización por capas y patrones de base | Aceptada en Sprint 0 |
| [ADR-002 Modelo relacional](ADR-002-modelo-relacional-integrador.md) | PostgreSQL, Flyway y relaciones del dominio | Aceptada |
| [ADR-003 Autenticación](ADR-003-autenticacion-y-autorizacion.md) | BCrypt, JWT y Spring Security | Aceptada |
| [ADR-004 Patrones](ADR-004-patrones-de-diseno.md) | Repository, Factory, Observer, Strategy y Singleton | Aceptada |
| [ADR-006 Alcance de producción](ADR-006-estrategia-produccion-pendiente.md) | Mantener el alcance en staging; no habilitar producción | Aceptada como límite del prototipo (2026-11-19) |

El procedimiento de staging está en [Despliegue a staging](../deploy-staging.md). La configuración y la verificación del nuevo entorno están en [ADR-007 Producción en Render y Neon](ADR-007-despliegue-produccion-paas.md).
