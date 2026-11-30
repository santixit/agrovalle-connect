# Recorrido técnico API en staging — 2026-11-30

**Revisión servida:** `644a9cdd758e9faa7a2ac8ca5c9461920f967838`
**Servicio:** `https://agrovalle-connect-staging.onrender.com`
**Datos:** cuentas, finca, cosecha y pedido sintéticos de prueba. No se usaron datos de clientes ni se registraron datos sintéticos en producción.

## Resultado observado

Todas las peticiones de la secuencia respondieron sin error HTTP y la aplicación devolvió recursos/estados esperados:

1. Login de agricultor sintético.
2. Registrar finca en Dagua y consultar su parcela.
3. Publicar cosecha de prueba y consultar el detalle público.
4. Cambiar la oferta a agotada y volver a disponible para probar el flujo de compra.
5. Login de comprador sintético. La consulta `GET /api/v1/productos?municipio=Dagua&categoria=Frutas` devolvió la cosecha sintética `Mango Demo Entrega Final` de Dagua; la consulta filtrada fue confirmada de nuevo el 30-nov.
6. Crear una reserva de 1 kg; el agricultor la confirmó y preparó.
7. Programar el despacho para Dagua con fecha, franja y ruta de prueba.
8. Marcar salida a ruta y entrega completada.
9. Consultar la reserva desde el comprador: el estado final devuelto fue `ENTREGADO`, con seis eventos de trazabilidad.
10. Consultar el promedio regional de la categoría Frutas después de completar la venta.

Las respuestas de los endpoints revisados estuvieron en el rango exitoso 2xx. La consulta final de salud respondió `UP`, servicio `agrovalle-connect`, revisión `644a9cdd...`.

## Alcance y límites

Esta fue una verificación técnica del recorrido por API en staging. No es una captura de una presentación en vivo, no acredita aceptación del Product Owner y no reemplaza la demo solicitada en producción durante la sesión de 15 minutos. Para la defensa, repetir el recorrido con el equipo en pantalla, usar la URL de producción y mostrar el resultado a los evaluadores. Evitar credenciales, tokens y datos personales en la grabación.

La suite CI del mismo commit ejecutó además Playwright para el recorrido crítico de marketplace; ver [workflow](https://github.com/santixit/agrovalle-connect/actions/runs/46507629190).
