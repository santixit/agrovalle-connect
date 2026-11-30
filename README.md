# AgroValle Connect

[![CI](https://github.com/santixit/agrovalle-connect/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/santixit/agrovalle-connect/actions/workflows/ci.yml)

AgroValle Connect es una aplicación web para conectar a pequeños y medianos agricultores del Valle del Cauca con compradores, restaurantes y comercios de Cali. Publica cosechas con cantidad, precio y fecha, facilita contacto y reservas, y conserva el avance logístico.

## Visión del producto

Para pequeños y medianos productores del Valle del Cauca que necesitan vender sus cosechas directamente, AgroValle Connect es una plataforma web de comercio agrícola que conecta su oferta con comerciantes y restaurantes de Cali y la región. A diferencia de la venta mediante cadenas largas de intermediarios, ofrece catálogo por municipio, contacto directo y coordinación de reservas y entregas.

## Enlaces del proyecto

- Repositorio: [santixit/agrovalle-connect](https://github.com/santixit/agrovalle-connect)
- Tablero Kanban: [Agrovalle-Kamba](https://github.com/users/santixit/projects/3/views/1)
- Aplicación publicada en staging: [AgroValle Connect](https://agrovalle-connect-staging.onrender.com/)

## Integrantes y roles

| Integrante | Rol / responsabilidad |
|---|---|
| Danny Alexander Gómez | Scrum Master / facilitación |
| Michelle Guerrero Arboleda | Developer |
| Starlin Gómez Asprilla | Developer / pruebas y calidad |
| Raúl Santiago Carrillo Hernández | Product Owner / gestión del Product Backlog |

## Estado funcional

El repositorio conserva la base inicial de Sprint 0 y añade los flujos del integrador. El alcance actual incluye registro e inicio de sesión con JWT, catálogo y filtros, publicación de ofertas, consulta de precios a partir de entregas registradas, fincas, contactos con notificación, reservas con control transaccional de inventario, estados, despachos, trazabilidad, favoritos y reporte administrativo. La web de demostración se sirve desde Spring Boot en `/`.

El rol `ADMIN` se asigna mediante aprovisionamiento controlado de la cuenta, nunca por registro público.

## Tecnologías y arquitectura

- Java 17 y Spring Boot 3.3.4; Maven.
- PostgreSQL y Flyway; H2 se usa en la suite local.
- HTML, CSS y JavaScript sin dependencias externas para la interfaz de demostración.
- JUnit 5, JaCoCo (mínimo de línea 60%) y Checkstyle.
- GitHub Actions ejecuta CI en `ci.yml` (compilación, migraciones, pruebas, Checkstyle, JaCoCo y E2E) y llama a `cd.yml` solo tras calidad exitosa en `main`; la base del job CI es PostgreSQL 16.

El backend se organiza en `controller → service → repository → domain`, con DTOs validados y un manejador REST centralizado de errores. Flyway es la única fuente de evolución del esquema. Las migraciones ya aplicadas no se editan: cada cambio nuevo se agrega como `Vn__descripcion.sql`.

## Historias implementadas

| HU | Flujo | Estado |
|---|---|---|
| HU-01 | Registro de agricultores | Implementada; correo y contraseña opcionales en perfiles heredados, requeridos para acceso JWT |
| HU-02 | Publicación autenticada de cosechas | Implementada para rol `AGRICULTOR` |
| HU-03 | Promedio de precios recientes | Implementada con hasta 50 transacciones completadas por categoría en las últimas 24 horas; sin ventas muestra promedio nulo |
| HU-04 | Filtro de catálogo por municipio/categoría | Implementada |
| HU-05 | Contacto del comprador y aviso al agricultor | Implementada |
| HU-06 | Registro de finca y asociación a oferta | Implementada |
| HU-07 | Consulta del perfil del agricultor | Implementada; devuelve datos públicos del perfil asociado al identificador |
| HU-08 | Carrito, reservas y reducción segura de inventario | Implementada; consolida productos repetidos y crea un pedido por agricultor en una transacción con bloqueo de filas |
| HU-09 | Cambio de estado de una oferta propia | Implementada para `AGRICULTOR` |
| HU-10 | Detalle público de oferta | Implementada sin exponer cédula ni credenciales |
| HU-11 | Notificación por contacto y cambios del pedido | Implementada mediante eventos transaccionales |
| HU-12 | Preparación, programación y salida a ruta | Implementada con eventos visibles para seguimiento del pedido |
| HU-13 | Consulta cronológica de trazabilidad | Implementada para el comprador dueño del pedido |
| HU-14 | Favoritos del comprador | Implementada |
| HU-15 | Reporte de actividad por fechas | Implementada y restringida a `ADMIN` |

Las prioridades MoSCoW del [Product Backlog](docs/requirements/product-backlog-bdd.md) reflejan el alcance del primer incremento; esta tabla resume el estado técnico que el repositorio declara actualmente. Por eso una historia que quedó fuera de aquel incremento puede aparecer implementada en el producto actual.

La definición de HU-07 para el Primer Corte como consulta pública de datos no sensibles del agricultor aparece en el [Product Backlog](docs/requirements/product-backlog-bdd.md), según la decisión del [issue #46](https://github.com/santixit/agrovalle-connect/issues/46). La comparación entre Backlog y Sprint Planning está en [docs/sprints/sprint-1/evidencias/comparacion-historias-backlog.md](docs/sprints/sprint-1/evidencias/comparacion-historias-backlog.md). Siguen pendientes las confirmaciones de integrantes que no comentaron en el issue. El registro de compradores es una capacidad adicional del software y no sustituye esa historia.

## Preparar el entorno

Requisitos: JDK 17, Git y Docker Compose, o un PostgreSQL 16+ local. Para iniciar PostgreSQL incluido con Docker Compose y la configuración predeterminada del proyecto:

```powershell
docker compose up -d db
.\scripts\run-local.ps1
```

`docker-compose.yml` configura PostgreSQL para desarrollo local. La contraseña declarada en Compose se aplica cuando PostgreSQL inicializa por primera vez el volumen; cambiar ese valor después no cambia la contraseña de una base que ya existe. El script de Spring solicita la contraseña actual del usuario de la base. Si la aplicación falla con `28P01`, confirma que ambas coincidan antes de cambiar o borrar el volumen local.

Si existe `.env.local` con `DATABASE_URL_UNPOOLED` o `DATABASE_URL` de Neon, el script usa esa conexión automáticamente y oculta las credenciales. Prefiere `DATABASE_URL_UNPOOLED` porque Flyway ejecuta migraciones al iniciar la aplicación. El script convierte la URL de PostgreSQL a JDBC y entrega usuario y contraseña a Spring Boot como variables de entorno. El archivo está excluido de Git; nunca lo agregues al repositorio. Sin esas variables, el script conserva el flujo local y solicita la contraseña sin guardarla en el repositorio. También genera un secreto JWT temporal para esa ejecución.

Para obtener el archivo de entorno de una rama Neon ya vinculada, ejecuta `neon env pull --file .env.local` desde la raíz del proyecto. Si aún no está vinculada, usa `neon link` con el proyecto y la rama correctos primero. No uses `neon deploy` solo para descargar credenciales: ese comando aplica configuración declarada en `neon.ts` y puede cambiar servicios remotos. Para usar otra instancia PostgreSQL local, pasa su URL y usuario. Ejemplo con una base cuyo nombre contiene un espacio:

```powershell
.\scripts\run-local.ps1 -DbUrl 'jdbc:postgresql://localhost:5432/agrovalle%20conect' -DbUsername 'postgres'
```

Si prefieres iniciar Spring Boot manualmente, define la conexión y genera un secreto Base64 válido en PowerShell:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/agrovalle_connect'
$env:DB_USERNAME = 'agrovalle'
$env:DB_PASSWORD = Read-Host 'Contraseña de PostgreSQL'
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try {
  $rng.GetBytes($bytes)
  $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
} finally {
  $rng.Dispose()
}
.\mvnw.cmd spring-boot:run
```

Abre `http://localhost:8080/`. Las migraciones Flyway crean y validan el esquema al iniciar. Detén la aplicación con `Ctrl+C`. En producción, el secreto JWT y las credenciales de la base se deben administrar como secretos del proveedor; no se deben copiar al repositorio.
## Pruebas y calidad

```powershell
.\mvnw.cmd clean verify
```

El comando compila con `--release 17`, ejecuta JUnit 5, Flyway sobre H2 local, Checkstyle y la regla JaCoCo. El informe HTML queda en `target/site/jacoco/index.html`. GitHub Actions usa el perfil `ci` y PostgreSQL para validar el motor objetivo.

## API principal

Los endpoints usan `/api/v1` y JSON. Los roles se asignan en JWT: `AGRICULTOR`, `COMPRADOR` y `ADMIN`.

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/auth/register` | Público; crea perfil de agricultor y, si se envían ambos, cuenta JWT |
| POST | `/auth/register/comprador` | Público |
| POST | `/auth/login` | Público; devuelve Bearer JWT |
| GET | `/productores/{id}` | Público; datos de perfil no sensibles |
| GET | `/productos?municipio=Dagua&categoria=Frutas` | Público |
| GET | `/productos/{id}` | Público |
| POST | `/productos` | Agricultor |
| POST / GET | `/fincas` | Agricultor |
| PATCH | `/productos/{id}/estado` | Dueño agricultor |
| GET | `/precios/regionales?categoria=Frutas` | Público; últimas 50 ventas completadas de las últimas 24 horas |
| POST | `/contactos` | Comprador |
| POST | `/reservas` | Comprador |
| POST | `/reservas/carrito` | Comprador; consolida los artículos y agrupa pedidos por agricultor |
| POST | `/reservas/{id}/confirmar` | Agricultor dueño de las ofertas |
| POST | `/reservas/{id}/preparar` | Agricultor dueño; registra inicio de alistamiento |
| POST | `/despachos` | Agricultor dueño de la reserva confirmada |
| PATCH | `/despachos/{pedidoId}/en-ruta` | Agricultor dueño; registra salida y notifica al comprador |
| PATCH | `/despachos/{pedidoId}/entregado` | Agricultor dueño; registra transacciones de precio |
| GET | `/reservas/{id}/trazabilidad` | Comprador propietario |
| GET / POST / DELETE | `/favoritos` y `/favoritos/{productoId}` | Comprador |
| GET | `/notificaciones/mias` | Cuenta autenticada |
| GET | `/admin/reportes/actividad?desde=AAAA-MM-DD&hasta=AAAA-MM-DD` | Admin |

Errores usan códigos HTTP: validación 400, autenticación 401, autorización 403, no encontrado 404 y conflictos de duplicidad/inventario/estado 409. Las contraseñas se guardan con BCrypt. La interfaz mantiene el token solo en memoria de la pestaña.

## Patrones y decisiones

- **Repository:** repositorios Spring Data aíslan consultas JPA y la persistencia PostgreSQL.
- **Factory:** `UsuarioFactory` crea credenciales con hash y rol consistente según la clase de cuenta.
- **Observer:** eventos de contacto y cambio de pedido se publican tras completar la transacción; `NotificacionObserver` los convierte en notificaciones persistidas.
- **Singleton:** `ReglasDisponibilidad` es un componente sin estado administrado como singleton por Spring; centraliza la regla de inventario usada por reservas.

Los diagramas y decisiones deben mantenerse sincronizados con el código. Consulta [UML consolidado](docs/architecture/diagramas-uml.md) y el [índice de decisiones](docs/architecture-decisions/README.md).

## Estrategia de ramas y trabajo colaborativo

Se mantiene Trunk-Based Development: `main` permanece estable y las historias se desarrollan en ramas cortas `feature/HU-XX-descripcion`. Todo cambio llega mediante Pull Request, Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`) y CI en verde. GitHub reporta `main` como protegida; la configuración de aprobaciones y checks requeridos debe verificarse en Settings según el [procedimiento de protección](docs/branch-protection.md). Los PR usan la [plantilla del repositorio](.github/pull_request_template.md).

```mermaid
gitGraph
   commit id: "chore: scaffold"
   branch feature/HU-01-registro
   checkout feature/HU-01-registro
   commit id: "feat: registro seguro"
   checkout main
   merge feature/HU-01-registro
   branch feature/HU-02-productos
   checkout feature/HU-02-productos
   commit id: "feat: publicar cosechas"
   checkout main
   merge feature/HU-02-productos
```

## Referencias

- [Índice de documentación](docs/README.md)
- [Contratos REST y ejemplos de API](docs/api/contratos-rest.md)
- [Product Backlog y BDD](docs/requirements/product-backlog-bdd.md)
- [SRS, Product Backlog y REQ-01](docs/requirements/README.md); la SRS es la línea base de trabajo y documenta su estado y límites de revisión.
- [Definition of Done](docs/dod.md)
- [Políticas Kanban, límites WIP y métricas de flujo](docs/kanban-policies.md)
- [Procedimiento de captura de métricas](docs/metrics/captura-de-metricas.md); el reporte distingue métricas no calculables por falta de historial.
- [Flujo de ramas y protección de main](docs/branch-protection.md)
- [Estrategia de pruebas, pirámide y TDD](docs/estrategia-pruebas.md)
- [Índice de Sprints](docs/sprints/README.md)
- [Planificación Sprint 1](docs/sprints/sprint-1/planning.md)
- [Registro de Sprint 2](docs/sprints/sprint-2/README.md): el periodo y objetivo están identificados como reconstruidos; no se afirma una selección formal de historias sin evidencia.
- [Registro de coordinación asíncrona](docs/sprints/sprint-1/bitacora-daily-scrum.md)
- [Review Sprint 1](docs/sprints/sprint-1/review.md), [retrospectiva](docs/sprints/sprint-1/retrospective.md)
- [Paquete archivado del Segundo Corte](docs/entregables/segundo-corte/README.md), con el estado histórico de su evidencia.
- [Entrega archivada de Sprint 0](docs/entregables/sprint-0/README.md)
- [Proyección de sprints, estimación de capacidad y dependencias](docs/sprints/proyeccion.md)
- [Validación de Sprint 3](docs/sprints/sprint-3/README.md): planning, review, retrospectiva, checklist y guion están documentados; demo en staging y aceptación del PO siguen sin acreditarse.
- [Índice de evidencias](docs/evidencias/README.md), incluida la [disponibilidad de métricas Kanban](docs/evidencias/kanban-metricas-sesion7.md)
- [Colección Postman inicial](docs/postman/agrovalle-sprint-1.postman_collection.json)
- [Diagramas UML](docs/architecture/diagramas-uml.md)
- [Sprint de diseno y artefactos de arquitectura](docs/diseno/README.md)
- [Especificación de Requisitos del Sistema (SRS)](docs/requirements/system-requirements-specification.md) y [REQ-01 formal](docs/requirements/ieee-29148-req01.md); la SRS está consolidada en borrador y falta la revisión/aprobación del PO y equipo.
- [Métricas de flujo del tercer corte](docs/metrics/sprint-metrics-corte3.md), con estado de disponibilidad de datos.
- [ADR 001 Arquitectura](docs/architecture-decisions/ADR-001-arquitectura-inicial.md)
- [ADR 002 Modelo relacional](docs/architecture-decisions/ADR-002-modelo-relacional-integrador.md)
- [ADR 003 Seguridad JWT](docs/architecture-decisions/ADR-003-autenticacion-y-autorizacion.md)
- [ADR 004 Patrones](docs/architecture-decisions/ADR-004-patrones-de-diseno.md)
- [Despliegue a staging](docs/deploy-staging.md)
- [Configuración y verificación de producción](docs/architecture-decisions/ADR-007-despliegue-produccion-paas.md)
