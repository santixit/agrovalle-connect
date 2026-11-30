# ADR-007. Producción académica en Render y Neon

Para el tercer corte se incorpora un servicio web de producción, separado de staging. Esta decisión amplía el alcance del ADR-006. La demostración utiliza datos sintéticos.

El servicio Docker usa el perfil Spring `prod`. En Neon, Flyway aplica las migraciones a `agrovalle_produccion` en la rama `production` y Hibernate valida las entidades al arrancar.

## Configuración inicial

1. En Render, importar el Blueprint `render.yaml` de este repositorio cuando esté en `main`. Confirmar la instancia gratuita. Render genera la clave JWT del servicio.
2. En el formulario privado del Blueprint introducir la URL JDBC directa de Neon con SSL, el usuario y la contraseña de la base de producción. Introducir usuario y contraseña en sus campos separados.
3. En GitHub, crear el entorno `production`. Guardar la URL pública asignada por Render como variable `PRODUCTION_URL` y el Deploy Hook completo de ese servicio como secreto `PRODUCTION_DEPLOY_HOOK`.
4. Un push a `main` ejecuta CI y verifica staging. Después, CD solicita el despliegue del commit probado y consulta `GET /api/v1/estado` hasta obtener HTTP 200, estado UP y el SHA esperado. Para repetir una ejecución afectada por la configuración inicial, volver a ejecutar los trabajos fallidos en Actions.

## Evidencia de entrega

Registrar la URL pública definitiva y el enlace a la ejecución aprobada después de verificar el servicio. Para revertir una versión, evaluar primero la compatibilidad con las migraciones aplicadas y promover el commit de reversión mediante el mismo flujo.
