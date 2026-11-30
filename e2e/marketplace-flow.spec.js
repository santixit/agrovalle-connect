const { test, expect } = require('@playwright/test');
const { randomUUID } = require('node:crypto');

test('agricultor y comprador publican, reservan y conversan desde el navegador', async ({ page }) => {
  test.setTimeout(60_000);
  const suffix = randomUUID().replaceAll('-', '').slice(0, 12);
  const farmerEmail = `agricultor-${suffix}@example.com`;
  const buyerEmail = `comprador-${suffix}@example.com`;
  const password = 'ClaveSegura2026';
  const productName = `Mango E2E ${suffix}`;
  const farmName = `Finca E2E ${suffix}`;

  await page.goto('/#catalogo-seccion');
  await expect(page).toHaveURL(/#acceso-seccion$/);
  await expect(page.locator('#catalogo-seccion')).toBeHidden();
  await expect(page.locator('.value-strip')).toBeHidden();
  await page.goto('/');
  await expect(page.locator('header')).toBeVisible();
  await expect(page.locator('#inicio-seccion')).toBeVisible();
  await expect(page.locator('#catalogo-seccion')).toBeHidden();
  await expect(page.locator('.value-strip')).toBeHidden();
  await expect(page.locator('#catalog-search-form')).toHaveCount(0);
  await expect(page.locator('header nav a')).toHaveCount(0);
  const openRegistration = async () => {
    await page.locator('#register-link').click();
  };
  await openRegistration();
  await expect(page.locator('body')).toHaveAttribute('data-view', 'registro');
  await expect(page.locator('header')).toBeVisible();
  await expect(page.locator('#login-form')).toBeHidden();
  await expect(page.locator('#registro-form')).toBeVisible();
  await page.locator('#registro-form [name="nombre"]').fill(`Agricultor ${suffix}`);
  await page.locator('#registro-form [name="correo"]').fill(farmerEmail);
  await page.locator('#registro-form [name="contrasena"]').fill(password);
  await page.locator('#registro-form [name="cedula"]').fill(suffix);
  await page.locator('#registro-form [name="telefono"]').fill('3001234567');
  await page.locator('#registro-form [name="ubicacion_valle"]').fill('Dagua');
  await page.locator('#registro-form button').click();
  await expect(page.locator('#auth-toast')).toContainText('Cuenta creada.');
  await expect(page.locator('#auth-toast')).toBeVisible();

  await page.locator('#login-form [name="correo"]').fill(farmerEmail);
  await page.locator('#login-form [name="contrasena"]').fill(password);
  await page.locator('#login-form button[type="submit"]').click();
  await expect(page.locator('#auth-toast')).toHaveText('Sesión iniciada como AGRICULTOR.');
  await expect(page.locator('#inicio-seccion')).toBeHidden();
  await expect(page.locator('input[type="file"]')).toHaveCount(0);
  await expect(page.locator('#farmer-publish-view')).toBeHidden();
  await page.locator('#agricultor-panel [data-dashboard-action="fincas"]').click();
  await expect(page.locator('#farmer-farms-view')).toBeVisible();
  await page.locator('.brand').click();
  await expect(page).toHaveURL(/#agricultor-panel$/);
  await expect(page.locator('#inicio-seccion')).toBeHidden();

  await page.locator('#agricultor-panel [data-dashboard-action="fincas"]').click();
  await page.locator('#finca-form [name="nombre"]').fill(farmName);
  await page.locator('#finca-form [name="municipio"]').fill('Dagua');
  await page.locator('#finca-form [name="direccion"]').fill('Vereda de prueba');
  await page.locator('#finca-form button').click();
  await expect(page.locator('#farm-status')).toHaveText('Finca registrada correctamente.');
  await page.locator('#agricultor-panel [data-dashboard-action="publicar"]').click();
  await page.locator('#parcela-select').selectOption({
    label: `${farmName} · GENERAL · Dagua`,
  });

  await page.locator('#producto-form [name="nombre"]').fill(productName);
  await page.locator('#producto-form [name="categoria"]').fill('Frutas');
  await expect(page.locator('#producto-form [name="municipio"]')).toHaveValue('Dagua');
  await page.locator('#producto-form [name="cantidadKg"]').fill('150');
  await page.locator('#producto-form [name="precioPorKg"]').fill('2000');
  await page.locator('#producto-form [name="fecha_cosecha"]')
    .fill(new Date(Date.now() + 86_400_000).toISOString().slice(0, 10));
  await page.locator('#producto-form button').click();
  await expect(page.locator('#product-status')).toHaveText('Oferta publicada correctamente.');
  await expect(page.locator('#catalogo article').filter({ hasText: productName })).toHaveCount(1);

  await page.locator('#header-login').click();
  await openRegistration();
  await page.locator('#registro-form [name="tipo"]').selectOption('COMPRADOR');
  await page.locator('#registro-form [name="nombre"]').fill(`Comprador ${suffix}`);
  await page.locator('#registro-form [name="correo"]').fill(buyerEmail);
  await page.locator('#registro-form [name="contrasena"]').fill(password);
  await page.locator('#registro-form [name="cedula"]').fill(`${suffix}B`);
  await page.locator('#registro-form [name="telefono"]').fill('3001234568');
  await page.locator('#registro-form button').click();
  await expect(page.locator('#auth-toast')).toContainText('Cuenta creada.');

  await page.locator('#login-form [name="correo"]').fill(buyerEmail);
  await page.locator('#login-form [name="contrasena"]').fill(password);
  await page.locator('#login-form button[type="submit"]').click();
  await expect(page.locator('#auth-toast')).toHaveText('Sesión iniciada como COMPRADOR.');
  await expect(page.locator('#inicio-seccion')).toBeHidden();
  await expect(page.locator('#catalogo-seccion')).toBeVisible();
  await expect(page.locator('#buyer-orders-preview')).toBeVisible();
  await expect(page.locator('#buyer-orders-link')).toBeVisible();

  const offer = page.locator('#catalogo article').filter({ hasText: productName });
  await expect(offer).toBeVisible();
  await offer.getByRole('button', { name: 'Contactar' }).click();
  const contactForm = offer.locator('.product-action-form');
  await contactForm.locator('[name="mensaje"]').fill('¿Tiene disponibilidad para esta semana?');
  await contactForm.getByRole('button', { name: 'Enviar mensaje' }).click();
  await expect(contactForm).toContainText('Mi cuenta');
  await page.locator('#buyer-conversations-link').click();
  await page.getByRole('button', { name: 'Abrir conversación' }).click();
  await page.locator('#buyer-chat-form [name="mensaje"]').fill('Quedo atento, gracias.');
  await page.locator('#buyer-chat-form button').click();
  await expect(page.locator('#buyer-chat-messages')).toContainText('Quedo atento, gracias.');
  await page.locator('.brand').click();
  await offer.getByRole('button', { name: 'Reservar' }).click();
  const reservationForm = offer.locator('.product-action-form');
  await reservationForm.locator('[name="cantidad"]').fill('101');
  await reservationForm.getByRole('button', { name: 'Confirmar reserva' }).click();
  await expect(page.locator('#actividad-status')).toHaveText('1 pedido(s) encontrado(s).');
  await expect(page.locator('#actividad article')).toContainText('Pedido #');
  await page.locator('.brand').click();
  await expect(page.locator('#catalogo article').filter({ hasText: productName }))
    .toContainText('49 kg disponibles');

  await page.reload();
  await expect(page.locator('body')).toHaveAttribute('data-view', 'inicio');
  await page.locator('#login-form [name="correo"]').fill(farmerEmail);
  await page.locator('#login-form [name="contrasena"]').fill(password);
  await page.locator('#login-form button[type="submit"]').click();
  await page.locator('#farmer-messages-link').click();
  await expect(page.locator('#farmer-contact-list')).toContainText('¿Tiene disponibilidad para esta semana?');
  await page.locator('#farmer-contact-list').getByRole('button', { name: 'Abrir conversación' }).click();
  await expect(page.locator('#farmer-chat-messages')).toContainText('Quedo atento, gracias.');
  await page.locator('#farmer-chat-form [name="mensaje"]').fill('Sí, tendremos cosecha el viernes.');
  await page.locator('#farmer-chat-form button').click();
  await expect(page.locator('#farmer-chat-messages')).toContainText('Sí, tendremos cosecha el viernes.');

  await page.locator('#farmer-orders-link').click();
  const farmerOrder = page.locator('#farmer-orders-list article').filter({ hasText: productName });
  await expect(farmerOrder).toContainText('Reserva recibida');
  await farmerOrder.getByRole('button', { name: 'Confirmar reserva' }).click();
  await expect(farmerOrder).toContainText('Confirmada');

  await page.locator('#header-login').click();
  await page.locator('#login-form [name="correo"]').fill(buyerEmail);
  await page.locator('#login-form [name="contrasena"]').fill(password);
  await page.locator('#login-form button[type="submit"]').click();
  const buyerOrder = page.locator('#buyer-orders-list .buyer-order-card').filter({ hasText: productName });
  await expect(buyerOrder).toContainText('Confirmada');
  await buyerOrder.getByText('Ver actualizaciones del agricultor').click();
  await expect(buyerOrder).toContainText('Reserva confirmada por el agricultor');

  await page.locator('#header-login').click();
  await page.locator('#login-form [name="correo"]').fill(farmerEmail);
  await page.locator('#login-form [name="contrasena"]').fill(password);
  await page.locator('#login-form button[type="submit"]').click();

  await page.locator('#farmer-orders-link').click();
  await farmerOrder.getByRole('button', { name: 'Iniciar preparación' }).click();
  await expect(farmerOrder).toContainText('En preparación');
  await farmerOrder.getByRole('button', { name: 'Programar despacho' }).click();
  const dispatchForm = farmerOrder.locator('.dispatch-form');
  await dispatchForm.locator('[name="fecha_programada"]')
    .fill(new Date(Date.now() + 86_400_000).toISOString().slice(0, 10));
  await dispatchForm.locator('[name="franjaHoraria"]').fill('8:00 a. m. - 12:00 p. m.');
  await dispatchForm.locator('[name="municipio_destino"]').selectOption('Dagua');
  await dispatchForm.locator('[name="ruta"]').fill('Ruta de prueba');
  await dispatchForm.getByRole('button', { name: 'Programar despacho' }).click();
  await expect(farmerOrder).toContainText('Despacho programado');
  await farmerOrder.getByRole('button', { name: 'Marcar salida a ruta' }).click();
  await expect(farmerOrder).toContainText('En ruta');
  await farmerOrder.getByRole('button', { name: 'Marcar entrega completada' }).click();
  await expect(farmerOrder).toContainText('Entregada');

  await page.locator('#header-login').click();
  await page.locator('#login-form [name="correo"]').fill(buyerEmail);
  await page.locator('#login-form [name="contrasena"]').fill(password);
  await page.locator('#login-form button[type="submit"]').click();
  const deliveredOrder = page.locator('#buyer-orders-list .buyer-order-card').filter({ hasText: productName });
  await expect(deliveredOrder).toContainText('Entregada');
  await deliveredOrder.getByText('Ver actualizaciones del agricultor').click();
  await expect(deliveredOrder).toContainText('Entrega completada');

  await page.locator('#header-login').click();
  await page.locator('#login-form [name="correo"]').fill(farmerEmail);
  await page.locator('#login-form [name="contrasena"]').fill(password);
  await page.locator('#login-form button[type="submit"]').click();

  await page.locator('#farmer-products-link').click();
  const farmerOffer = page.locator('#farmer-products-list article').filter({ hasText: productName });
  await expect(farmerOffer).toBeVisible();
  page.once('dialog', (dialog) => dialog.accept());
  await farmerOffer.getByRole('button', { name: 'Eliminar publicación' }).click();
  await expect(page.locator('#farmer-products-status'))
    .toContainText('Publicación retirada del catálogo.');
  await expect(farmerOffer).toHaveCount(0);
});
