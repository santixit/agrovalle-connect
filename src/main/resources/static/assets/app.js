async function cargarVistas() {
  const main = document.getElementById('app-pages');
  const archivos = [
    '/assets/vistas/inicio.html',
    '/assets/vistas/beneficios.html',
    '/assets/vistas/agricultor.html',
    '/assets/vistas/catalogo.html',
    '/assets/vistas/carrito.html',
    '/assets/vistas/cuenta.html',
    '/assets/vistas/administracion.html'
  ];

  try {
    const respuestas = await Promise.all(archivos.map(async (archivo) => {
      const respuesta = await fetch(archivo);
      if (!respuesta.ok) throw new Error(`No se pudo cargar ${archivo}`);
      return respuesta.text();
    }));
    main.innerHTML = respuestas.join('\n');
    iniciarAgroValle();
  } catch (error) {
    const aviso = document.createElement('p');
    aviso.className = 'empty-state';
    aviso.textContent = 'No se pudo cargar la página. Intenta actualizarla.';
    main.replaceChildren(aviso);
    console.error('Falló la carga de las secciones.', error);
  }
}

function iniciarAgroValle() {
    const api = '/api/v1';
    let token = null;
    let rol = null;
    let userId = null;
    let vistaActividad = null;
    let contactoActivo = null;
    let carrito;
    try {
      carrito = new Map(JSON.parse(sessionStorage.getItem('agrovalle-carrito') || '[]')
        .map(([id, item]) => [Number(id), item]));
    } catch { carrito = new Map(); }
    const byId = (id) => document.getElementById(id);
    const formData = (form) => Object.fromEntries(new FormData(form).entries());
    const tell = (id, text) => { byId(id).textContent = text; };
    let authToastTimer;
    function showAuthToast(message, type = 'success') {
      const toast = byId('auth-toast');
      toast.textContent = message;
      toast.dataset.type = type;
      toast.classList.add('is-visible');
      window.clearTimeout(authToastTimer);
      authToastTimer = window.setTimeout(() => toast.classList.remove('is-visible'), 4500);
    }
    function rutaPrincipal() {
      return rol === 'AGRICULTOR' ? '#agricultor-panel'
        : rol === 'ADMIN' ? '#admin-panel'
          : rol === 'COMPRADOR' ? '#catalogo-seccion' : '#inicio-seccion';
    }
    function actualizarVista() {
      const fragment = decodeURIComponent(window.location.hash.slice(1));
      const registro = byId('registro-details');
      if (!token && fragment !== 'registro-details' && registro) registro.open = false;
      if (fragment === 'registro-details') {
        if (token) {
          window.location.hash = rol === 'AGRICULTOR' ? '#agricultor-panel'
            : rol === 'ADMIN' ? '#admin-panel' : '#cuenta-panel';
          return;
        }
        if (registro) registro.open = true;
        document.body.dataset.view = 'registro';
        return;
      }
      if (token && ['', 'inicio-seccion', 'acceso-seccion'].includes(fragment)) {
        const principal = rutaPrincipal().slice(1);
        if (fragment !== principal) {
          window.location.hash = `#${principal}`;
          return;
        }
      }
      const target = byId(fragment);
      const section = target?.closest('main > section');
      if (section?.id === 'catalogo-seccion' && !token) {
        document.body.dataset.view = 'ingreso';
        window.location.hash = '#acceso-seccion';
        return;
      }
      if (['agricultor-panel', 'admin-panel', 'cuenta-panel', 'carrito-seccion'].includes(section?.id) && !token) {
        document.body.dataset.view = 'ingreso';
        window.location.hash = '#acceso-seccion';
        return;
      }
      if (section?.id === 'catalogo-seccion') document.body.dataset.view = 'catalogo';
      else if (['agricultor-panel', 'admin-panel', 'cuenta-panel', 'carrito-seccion'].includes(section?.id)) {
        document.body.dataset.view = 'cuenta';
      } else document.body.dataset.view = 'inicio';
    }
    window.addEventListener('hashchange', actualizarVista);
    actualizarVista();
    const todayInBogota = () => {
      const parts = new Intl.DateTimeFormat('en', {
        timeZone: 'America/Bogota', year: 'numeric', month: '2-digit', day: '2-digit'
      }).formatToParts(new Date());
      const date = Object.fromEntries(parts.map(({ type, value }) => [type, value]));
      return `${date.year}-${date.month}-${date.day}`;
    };
    const harvestDate = byId('producto-form').elements.namedItem('fecha_cosecha');
    const setHarvestDateMinimum = () => {
      harvestDate.min = todayInBogota();
      if (!harvestDate.value || harvestDate.value < harvestDate.min) harvestDate.value = harvestDate.min;
    };
    setHarvestDateMinimum();
    const draftKey = 'agrovalle-oferta-borrador';
    let fincasRegistradas = [];
    let mostrarTodasFincas = false;
    const formatCop = (value) => new Intl.NumberFormat('es-CO', {
      style: 'currency', currency: 'COP', maximumFractionDigits: 0
    }).format(value);
    async function request(path, options = {}) {
      const headers = { ...(options.body ? { 'Content-Type': 'application/json' } : {}),
        ...(token ? { Authorization: `Bearer ${token}` } : {}), ...options.headers };
      const response = await fetch(api + path, { ...options, headers });
      if (response.status === 204) return null;
      const body = await response.json().catch(() => ({}));
      if (!response.ok) {
        const error = new Error(body.error || `Solicitud fallida (${response.status})`);
        error.status = response.status;
        throw error;
      }
      return body;
    }
    function actualizarPaneles() {
      document.body.dataset.authenticated = String(Boolean(token));
      document.body.dataset.role = token ? rol : '';
      byId('header-login').textContent = token ? 'Cerrar sesión' : 'Ingresar';
      byId('header-login').href = '#acceso-seccion';
      byId('login-fields').hidden = Boolean(token);
      byId('registro-details').hidden = Boolean(token);
      byId('register-link').hidden = Boolean(token);
      byId('session-greeting').hidden = !token;
      byId('session-greeting').textContent = token ? `Sesión activa · ${rol.toLocaleLowerCase('es-CO')}` : '';
      byId('session-account-link').hidden = !token || rol !== 'COMPRADOR';
      byId('acceso-titulo').textContent = token ? '¡Qué bueno tenerte!' : 'Iniciar sesión';
      byId('salir').hidden = !token;
      byId('cuenta-panel').hidden = !token || rol === 'AGRICULTOR';
      byId('agricultor-panel').hidden = rol !== 'AGRICULTOR';
      byId('admin-panel').hidden = rol !== 'ADMIN';
      byId('carrito-seccion').hidden = rol !== 'COMPRADOR';
      byId('carrito-link').hidden = rol !== 'COMPRADOR';
      byId('buyer-orders-link').hidden = rol !== 'COMPRADOR';
      byId('buyer-favorites-link').hidden = rol !== 'COMPRADOR';
      byId('buyer-conversations-link').hidden = rol !== 'COMPRADOR';
      byId('buyer-orders-preview').hidden = rol !== 'COMPRADOR';
      byId('ver-favoritos').hidden = rol !== 'COMPRADOR';
      byId('ver-contactos').hidden = rol !== 'COMPRADOR';
      byId('actividad-titulo').textContent = rol === 'AGRICULTOR' ? 'Mensajes y pedidos' : 'Mi actividad';
      byId('ver-pedidos').textContent = rol === 'AGRICULTOR' ? 'Ver reservas y despachos' : 'Ver reservas y pedidos';
      if (rol === 'AGRICULTOR') cambiarVistaAgricultor('resumen');
      renderCarrito();
      if (rol === 'AGRICULTOR') { cargarFincas(); cargarPanelAgricultor(); }
      if (rol === 'ADMIN') cargarReporteAdmin();
      if (token && rol === 'COMPRADOR') cargarResumenPedidos();
      if (token) {
        window.location.hash = rutaPrincipal();
      } else if (['#catalogo-seccion', '#agricultor-panel', '#admin-panel', '#cuenta-panel', '#carrito-seccion'].includes(window.location.hash)) {
        window.location.hash = '#inicio-seccion';
      }
    }
    byId('login-password-toggle').addEventListener('click', (event) => {
      const button = event.currentTarget;
      const password = byId('login-password');
      const visible = password.type === 'password';
      password.type = visible ? 'text' : 'password';
      button.textContent = visible ? 'Ocultar' : 'Mostrar';
      button.setAttribute('aria-pressed', String(visible));
    });
    async function cargarPanelAgricultor() {
      try {
        const [messages, products, orders] = await Promise.all([
          request('/contactos/mias'), request('/productos/mias'), request('/reservas/pendientes')
        ]);
        const contacts = messages.length;
        const activeOrders = orders.filter((item) => item.estado !== 'ENTREGADO');
        const active = activeOrders.length;
        const pending = orders.filter((item) => ['PENDIENTE', 'CONFIRMADO', 'PREPARANDO'].includes(item.estado)).length;
        const inCourse = orders.filter((item) => ['EN_DESPACHO', 'EN_RUTA'].includes(item.estado)).length;
        const delivered = orders.filter((item) => item.estado === 'ENTREGADO').length;
        byId('farmer-contact-count').textContent = String(contacts);
        byId('farmer-product-count').textContent = String(products.length);
        byId('farmer-order-count').textContent = String(active);
        byId('farmer-delivery-count').textContent = String(inCourse);
        byId('farmer-pending-count').textContent = String(pending);
        byId('farmer-course-count').textContent = String(inCourse);
        byId('farmer-delivered-count').textContent = String(delivered);
      } catch (error) { tell('farmer-dashboard-status', error.message); }
    }
    byId('login-form').addEventListener('submit', async (event) => {
      event.preventDefault();
      const form = event.currentTarget;
      try {
        const result = await request('/auth/login', { method: 'POST', body: JSON.stringify(formData(form)) });
        token = result.accessToken;
        const claims = JSON.parse(atob(token.split('.')[1]));
        rol = claims.scope;
        userId = Number(claims.sub);
        form.reset();
        actualizarPaneles();
        await buscar();
        showAuthToast(`Sesión iniciada como ${rol}.`);
      } catch (error) { showAuthToast(error.message, 'error'); }
    });
    byId('salir').addEventListener('click', () => { token = null; rol = null; userId = null; vistaActividad = null; contactoActivo = null; carrito.clear(); actualizarPaneles(); showAuthToast('Sesión cerrada.'); });
    byId('header-login').addEventListener('click', (event) => {
      if (!token) return;
      event.preventDefault(); byId('salir').click();
    });
    const registroForm = byId('registro-form');
    function actualizarCamposRegistro(tipo) {
      document.querySelectorAll('[data-farmer]').forEach((field) => {
        field.hidden = tipo !== 'AGRICULTOR';
        field.querySelector('input').required = !field.hidden;
      });
      document.querySelectorAll('[data-buyer]').forEach((field) => {
        field.hidden = tipo !== 'COMPRADOR';
      });
      registroForm.elements.namedItem('ubicacion_valle').required = tipo === 'AGRICULTOR';
    }
    actualizarCamposRegistro(registroForm.elements.namedItem('tipo').value);
    registroForm.addEventListener('change', (event) => {
      if (event.target.name === 'tipo') actualizarCamposRegistro(event.target.value);
    });
    byId('registro-form').addEventListener('submit', async (event) => {
      event.preventDefault();
      const form = event.currentTarget;
      const data = formData(form);
      const type = data.tipo;
      delete data.tipo;
      const path = type === 'AGRICULTOR' ? '/auth/register' : '/auth/register/comprador';
      try {
        await request(path, { method: 'POST', body: JSON.stringify(data) });
        showAuthToast('Cuenta creada. Ya puedes iniciar sesión.');
        form.reset();
        actualizarCamposRegistro(form.elements.namedItem('tipo').value);
        window.location.hash = '#acceso-seccion';
      } catch (error) { showAuthToast(error.message, 'error'); }
    });
    async function cargarFincas() {
      try {
        const fincas = await request('/fincas');
        fincasRegistradas = fincas;
        const farmSelect = byId('parcela-finca-select');
        farmSelect.replaceChildren(new Option('Selecciona una finca', ''));
        fincas.forEach((finca) => farmSelect.add(new Option(`${finca.nombre} · ${finca.municipio}`, finca.id)));
        const parcelas = await request('/parcelas/mias');
        const select = byId('parcela-select');
        select.replaceChildren(new Option('Sin finca asociada', ''));
        parcelas.forEach((parcela) => {
          const option = new Option(`${parcela.finca} · ${parcela.codigo} · ${parcela.municipio}`, parcela.id);
          option.dataset.municipio = parcela.municipio;
          select.add(option);
        });
        const draft = JSON.parse(localStorage.getItem(draftKey) || 'null');
        if (draft?.parcelaId) select.value = draft.parcelaId;
        const selectedMunicipality = select.selectedOptions[0]?.dataset.municipio;
        const municipalityField = byId('producto-form').elements.namedItem('municipio');
        if (selectedMunicipality) municipalityField.value = selectedMunicipality;
        municipalityField.readOnly = Boolean(selectedMunicipality);
        renderFincas();
      } catch (error) { tell('farm-status', error.message); }
    }
    function renderFincas() {
        const fincas = mostrarTodasFincas ? fincasRegistradas : fincasRegistradas.slice(0, 2);
        const farmItems = fincas.map((finca) => {
          const item = document.createElement('article'); item.className = 'farm-item';
          const name = document.createElement('strong'); name.textContent = finca.nombre;
          const place = document.createElement('span'); place.textContent = `${finca.municipio} · Agricultor`;
          item.append(name, place); return item;
        });
        byId('fincas-list').replaceChildren(...(farmItems.length ? farmItems
          : [Object.assign(document.createElement('p'), { className: 'muted', textContent: token ? 'Todavía no tienes fincas registradas.' : 'Inicia sesión para ver tus fincas.' })]));
        const more = byId('ver-mas-fincas');
        more.hidden = fincasRegistradas.length <= 2;
        more.textContent = mostrarTodasFincas ? 'Ver menos' : 'Ver más';
    }
    byId('ver-mas-fincas').addEventListener('click', () => { mostrarTodasFincas = !mostrarTodasFincas; renderFincas(); });
    byId('parcela-select').addEventListener('change', (event) => {
      const municipality = event.currentTarget.selectedOptions[0]?.dataset.municipio;
      const field = byId('producto-form').elements.namedItem('municipio');
      field.readOnly = Boolean(municipality);
      if (municipality) field.value = municipality;
      else field.value = '';
    });
    byId('finca-form').addEventListener('submit', async (event) => {
      event.preventDefault();
      const form = event.currentTarget;
      try { await request('/fincas', { method: 'POST', body: JSON.stringify(formData(form)) });
        tell('farm-status', 'Finca registrada correctamente.'); form.reset(); await cargarFincas();
      } catch (error) { tell('farm-status', error.message); }
    });
    byId('parcela-form').addEventListener('submit', async (event) => {
      event.preventDefault();
      const form = event.currentTarget;
      const data = formData(form);
      const fincaId = Number(data.fincaId);
      delete data.fincaId;
      try {
        await request(`/fincas/${fincaId}/parcelas`, { method: 'POST', body: JSON.stringify(data) });
        tell('farm-status', 'Parcela registrada correctamente.'); form.reset(); await cargarFincas();
      } catch (error) { tell('farm-status', error.message); }
    });
    byId('producto-form').addEventListener('submit', async (event) => {
      event.preventDefault();
      const form = event.currentTarget;
      const data = formData(form);
      data.cantidadKg = Number(data.cantidadKg); data.precioPorKg = Number(data.precioPorKg);
      data.parcelaId = data.parcelaId ? Number(data.parcelaId) : null;
      try { await request('/productos', { method: 'POST', body: JSON.stringify(data) });
        localStorage.removeItem(draftKey);
        tell('product-status', 'Oferta publicada correctamente.'); form.reset(); setHarvestDateMinimum();
        await buscar();
        window.location.hash = '#catalogo-seccion';
      } catch (error) { tell('product-status', error.message); }
    });
    byId('guardar-borrador').addEventListener('click', () => {
      localStorage.setItem(draftKey, JSON.stringify(formData(byId('producto-form'))));
      tell('product-status', 'Borrador guardado en este navegador.');
    });
    try {
      const draft = JSON.parse(localStorage.getItem(draftKey) || 'null');
      if (draft) Object.entries(draft).forEach(([name, value]) => {
        const field = byId('producto-form').elements.namedItem(name);
        if (field) field.value = value;
      });
    } catch { localStorage.removeItem(draftKey); }
    function mostrarPrecioChart(container, average, comparison, labels) {
      const chart = document.createElement('div'); chart.className = 'price-chart';
      const title = document.createElement('p'); title.className = 'price-chart-title';
      title.textContent = 'Precio regional de referencia';
      const track = document.createElement('div'); track.className = 'price-chart-track';
      const max = Math.max(Number(average) || 0, Number(comparison) || 0, 1);
      const values = comparison == null ? [average] : [average, comparison];
      values.forEach((value, index) => {
        const bar = document.createElement('span'); bar.className = `price-chart-bar${index ? ' secondary' : ''}`;
        bar.style.height = `${Math.max(8, Math.round((Number(value) / max) * 100))}%`;
        bar.title = `${labels[index]}: ${formatCop(value)}/kg`; bar.setAttribute('aria-label', bar.title);
        track.append(bar);
      });
      const captions = document.createElement('div'); captions.className = 'price-chart-labels';
      labels.slice(0, values.length).forEach((label) => { const item = document.createElement('span'); item.textContent = label; captions.append(item); });
      chart.append(title, track, captions); container.replaceChildren(chart);
    }
    async function cargarDetalle(producto) {
      try {
        const detalle = await request(`/productos/${producto.id}`);
        const dialog = byId('producto-dialog'); const content = byId('detalle-contenido');
        const layout = document.createElement('div'); layout.className = 'detail-layout';
        const info = document.createElement('section'); info.className = 'detail-info';
        const title = document.createElement('h2'); title.id = 'detalle-titulo'; title.textContent = detalle.nombre;
        const origin = document.createElement('p'); origin.className = 'muted';
        origin.textContent = `${detalle.finca || 'Finca no informada'} · ${detalle.municipio} · ${detalle.agricultor || 'Agricultor no informado'}`;
        const facts = document.createElement('p'); facts.className = 'detail-facts';
        facts.textContent = `${formatCop(detalle.precio_por_kg)}/kg · ${detalle.cantidad_disponible_kg} kg disponibles · Fecha disponible: ${detalle.fecha_cosecha}`;
        info.append(title, origin, facts);
        const chart = document.createElement('div');
        try {
          const price = await request(`/precios/regionales?categoria=${encodeURIComponent(detalle.categoria)}`);
          if (price.transaccionesAnalizadas) mostrarPrecioChart(chart, price.promedioPorKg,
            detalle.precio_por_kg, ['Promedio regional', 'Esta oferta']);
          else chart.textContent = 'Aún no hay transacciones completadas para comparar precios en esta categoría.';
        } catch { chart.textContent = 'No se pudo consultar el precio regional en este momento.'; }
        const actions = document.createElement('div'); actions.className = 'detail-actions';
        if (token && rol === 'COMPRADOR') {
          const reserve = document.createElement('button'); reserve.textContent = 'Reservar';
          reserve.onclick = () => mostrarFormularioAccion(info, detalle, 'reserve');
          const contact = document.createElement('button'); contact.className = 'secondary'; contact.textContent = 'Contactar';
          contact.onclick = () => mostrarFormularioAccion(info, detalle, 'contact');
          const favorite = document.createElement('button'); favorite.className = 'secondary'; favorite.textContent = '☆ Guardar en favoritos';
          favorite.onclick = async () => { try { await request(`/favoritos/${detalle.id}`, { method: 'POST' }); tell('catalog-status', 'Oferta guardada en favoritos.'); favorite.textContent = '★ Guardado en favoritos'; } catch (error) { tell('catalog-status', error.message); } };
          actions.append(favorite, reserve, contact);
        } else if (token && rol === 'AGRICULTOR') {
          const note = document.createElement('p'); note.className = 'muted';
          note.textContent = 'Los compradores pueden contactarte desde su cuenta. Revisa los mensajes recibidos en tu panel.';
          actions.append(note);
        } else {
          const login = document.createElement('a'); login.className = 'header-login'; login.href = '#acceso-seccion';
          login.textContent = 'Ingresa para reservar o contactar'; actions.append(login);
        }
        info.append(chart, actions); layout.append(info); content.replaceChildren(layout);
        if (!dialog.open) dialog.showModal();
      } catch (error) { tell('catalog-status', error.message); }
    }
    byId('cerrar-detalle').addEventListener('click', () => byId('producto-dialog').close());
    byId('producto-dialog').addEventListener('click', (event) => {
      if (event.target === byId('producto-dialog')) byId('producto-dialog').close();
    });
    function tarjeta(producto) {
      const article = document.createElement('article'); article.className = 'card';
      const title = document.createElement('h3'); title.textContent = producto.nombre;
      const info = document.createElement('p'); info.textContent = `${producto.categoria} · ${producto.municipio}`;
      const amount = document.createElement('p');
      amount.textContent = producto.cantidad_kg == null ? 'Disponibilidad por confirmar'
        : `${producto.cantidad_disponible_kg ?? producto.cantidad_kg} kg disponibles · ${formatCop(producto.precio_por_kg)}/kg`;
      article.append(title, info, amount);
      const actions = document.createElement('div'); actions.className = 'actions';
      const detail = document.createElement('button'); detail.className = 'secondary'; detail.textContent = 'Ver detalles';
      detail.onclick = () => cargarDetalle(producto);
      actions.append(detail);
      if (token && rol === 'COMPRADOR') {
        const favorite = document.createElement('button'); favorite.className = 'secondary';
        favorite.textContent = '☆ Favorito'; favorite.setAttribute('aria-label', `Guardar ${producto.nombre} en favoritos`);
        favorite.onclick = async () => {
          try {
            await request(`/favoritos/${producto.id}`, { method: 'POST' });
            favorite.textContent = '★ Guardado'; tell('catalog-status', 'Oferta guardada en favoritos.');
          } catch (error) { tell('catalog-status', error.message); }
        };
        actions.append(favorite);
      }
      if (token && rol === 'COMPRADOR') {
        const reserve = document.createElement('button'); reserve.textContent = 'Reservar';
        reserve.onclick = () => mostrarFormularioAccion(article, producto, 'reserve');
        const add = document.createElement('button'); add.className = 'secondary';
        add.textContent = 'Agregar al carrito';
        add.onclick = () => mostrarFormularioAccion(article, producto, 'cart');
        const contact = document.createElement('button'); contact.className = 'secondary'; contact.textContent = 'Contactar';
        contact.onclick = () => mostrarFormularioAccion(article, producto, 'contact');
          actions.append(reserve, add, contact);
      }
      article.append(actions); return article;
    }
    function mostrarFormularioAccion(article, producto, tipo) {
      article.querySelector('.product-action-form')?.remove();
      const form = document.createElement('form'); form.className = 'product-action-form';
      const feedback = document.createElement('p'); feedback.className = 'status'; feedback.setAttribute('role', 'status');
      if (tipo === 'contact') {
        const label = document.createElement('label'); label.textContent = 'Mensaje para el agricultor';
        const message = document.createElement('textarea'); message.name = 'mensaje'; message.maxLength = 1000;
        message.required = true; message.placeholder = 'Cuéntale qué información necesitas…';
        label.append(message);
        const submit = document.createElement('button'); submit.textContent = 'Enviar mensaje';
        form.append(label, submit);
      } else {
        const label = document.createElement('label');
        label.textContent = tipo === 'reserve' ? 'Cantidad a reservar (kg)' : 'Cantidad para agregar (kg)';
        const quantity = document.createElement('input'); quantity.name = 'cantidad'; quantity.type = 'number';
        quantity.min = '0.01'; quantity.step = '0.01'; quantity.required = true;
        if (producto.cantidad_disponible_kg != null) {
          const enCarrito = tipo === 'cart' ? carrito.get(producto.id)?.cantidadKg ?? 0 : 0;
          quantity.max = Math.max(0, producto.cantidad_disponible_kg - enCarrito);
        }
        label.append(quantity);
        const submit = document.createElement('button'); submit.textContent = tipo === 'reserve'
          ? 'Confirmar reserva' : 'Agregar';
        form.append(label, submit);
      }
      form.append(feedback);
      form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const submit = form.querySelector('button'); submit.disabled = true;
        try {
          if (tipo === 'contact') {
            await request('/contactos', { method: 'POST', body: JSON.stringify({
              productoId: producto.id, mensaje: form.elements.namedItem('mensaje').value.trim()
            }) });
            feedback.textContent = 'Mensaje enviado. Puedes continuar la conversación desde “Mi cuenta” → “Mis conversaciones”.';
            form.reset();
          } else {
            const quantity = Number(form.elements.namedItem('cantidad').value);
            if (tipo === 'reserve') {
              await request('/reservas', { method: 'POST', body: JSON.stringify({
                productoId: producto.id, cantidad_kg: quantity
              }) });
              feedback.textContent = 'Reserva creada. Ahora puedes seguir cada cambio que registre el agricultor.';
              form.reset();
              await buscar();
              window.location.hash = '#cuenta-panel';
              await cargarPedidos();
            } else {
              const current = carrito.get(producto.id);
              carrito.set(producto.id, { productoId: producto.id, nombre: producto.nombre,
                cantidadKg: (current?.cantidadKg ?? 0) + quantity });
              renderCarrito();
              tell('carrito-status', `${producto.nombre} se agregó al carrito.`);
              byId('carrito-seccion').scrollIntoView({ behavior: 'smooth', block: 'start' });
              form.reset();
            }
          }
        } catch (error) {
          feedback.textContent = error.message;
        } finally {
          submit.disabled = false;
        }
      });
      article.append(form);
      form.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    }
    async function buscar() {
      const { municipio, categoria } = formData(byId('buscar-form'));
      const values = { municipio, categoria };
      const params = new URLSearchParams(Object.entries(values).filter(([, value]) => value.trim()));
      try {
        const query = byId('catalog-query')?.value.trim().toLocaleLowerCase('es') || '';
        const allProducts = await request(`/productos${params.size ? `?${params}` : ''}`);
        const producer = (byId('buscar-form').elements.namedItem('productor')?.value || '').trim().toLocaleLowerCase('es');
        const products = allProducts.filter((product) => {
          const matchesQuery = !query || `${product.nombre} ${product.municipio} ${product.categoria} ${product.agricultor || ''}`.toLocaleLowerCase('es').includes(query);
          const matchesProducer = !producer || (product.agricultor || '').toLocaleLowerCase('es').includes(producer);
          return matchesQuery && matchesProducer;
        });
        if (products.length === 0) {
          const empty = document.createElement('div'); empty.className = 'empty-state catalog-empty';
          const icon = document.createElement('span'); icon.className = 'catalog-empty-icon';
          icon.setAttribute('aria-hidden', 'true'); icon.textContent = '✳';
          const title = document.createElement('h3'); title.textContent = 'Todavía no hay cosechas publicadas';
          const message = document.createElement('p');
          message.textContent = 'Prueba más tarde o cambia los filtros; las nuevas cosechas del Valle aparecerán aquí.';
          const clear = document.createElement('button'); clear.type = 'button'; clear.className = 'secondary';
          clear.textContent = 'Quitar filtros'; clear.addEventListener('click', () => {
            byId('buscar-form').reset(); buscar();
          });
          empty.append(icon, title, message, clear);
          byId('catalogo').replaceChildren(empty);
        } else {
          byId('catalogo').replaceChildren(...products.map(tarjeta));
        }
        tell('catalog-status', `${products.length} oferta(s) encontrada(s).`);
      } catch (error) {
        const empty = document.createElement('div');
        empty.className = 'empty-state catalog-unavailable';
        const message = document.createElement('p');
        message.textContent = error.status === 404
          ? 'El catálogo no está disponible en este momento.'
          : 'No pudimos cargar las cosechas. Intenta de nuevo.';
        const retry = document.createElement('button');
        retry.type = 'button';
        retry.className = 'secondary';
        retry.textContent = 'Intentar de nuevo';
        retry.addEventListener('click', buscar);
        empty.append(message, retry);
        byId('catalogo').replaceChildren(empty);
        tell('catalog-status', '');
      }
    }
    function renderCarrito() {
      const lineas = [...carrito.values()].map((item) => {
        const card = document.createElement('article'); card.className = 'card';
        const detail = document.createElement('p');
        detail.textContent = `${item.nombre} · ${item.cantidadKg} kg`;
        const remove = document.createElement('button'); remove.className = 'secondary';
        remove.textContent = 'Quitar';
        remove.onclick = () => { carrito.delete(item.productoId); renderCarrito(); };
        card.append(detail, remove); return card;
      });
      byId('carrito-lineas').replaceChildren(...lineas);
      sessionStorage.setItem('agrovalle-carrito', JSON.stringify([...carrito.entries()]));
      byId('carrito-vacio').hidden = carrito.size > 0;
      const cartCount = byId('carrito-count');
      if (cartCount) cartCount.textContent = String(carrito.size);
      byId('confirmar-carrito').disabled = carrito.size === 0;
      byId('vaciar-carrito').disabled = carrito.size === 0;
    }
    byId('vaciar-carrito').addEventListener('click', () => {
      carrito.clear(); renderCarrito(); tell('carrito-status', 'Carrito vacío.');
    });
    byId('confirmar-carrito').addEventListener('click', async () => {
      if (carrito.size === 0) return;
      const items = [...carrito.values()].map(({ productoId, cantidadKg }) =>
        ({ productoId, cantidad_kg: cantidadKg }));
      try {
        const result = await request('/reservas/carrito', {
          method: 'POST', body: JSON.stringify({ items })
        });
        carrito.clear(); renderCarrito();
        tell('carrito-status', `Compra confirmada en ${result.pedidos.length} pedido(s), uno por agricultor.`);
        await buscar();
        window.location.hash = '#cuenta-panel';
        await cargarPedidos();
      } catch (error) { tell('carrito-status', error.message); }
    });
    byId('buscar-form').addEventListener('submit', (event) => { event.preventDefault(); buscar(); });
    const catalogSearchForm = byId('catalog-search-form');
    if (catalogSearchForm) catalogSearchForm.addEventListener('submit', (event) => {
      event.preventDefault(); window.location.hash = '#catalogo-seccion'; buscar();
    });
    const catalogQuery = byId('catalog-query');
    if (catalogQuery) catalogQuery.addEventListener('input', () => {
      window.clearTimeout(window.catalogSearchTimer);
      window.catalogSearchTimer = window.setTimeout(buscar, 250);
    });
    byId('limpiar').addEventListener('click', () => { byId('buscar-form').reset(); buscar(); });
    async function cargarFavoritos() {
      vistaActividad = 'favoritos';
      byId('actividad-titulo').textContent = 'Mis favoritos';
      byId('buyer-chat-view').hidden = true;
      try {
        const items = await request('/favoritos');
        const cards = items.map((favorite) => {
          const card = document.createElement('article'); card.className = 'card';
          const title = document.createElement('h3'); title.textContent = favorite.nombre;
          const details = document.createElement('p'); details.textContent = `${favorite.categoria} · ${favorite.municipio}`;
          const remove = document.createElement('button'); remove.type = 'button'; remove.className = 'secondary';
          remove.textContent = 'Quitar de favoritos';
          remove.addEventListener('click', async () => {
            remove.disabled = true;
            try {
              await request(`/favoritos/${favorite.productoId}`, { method: 'DELETE' });
              tell('actividad-status', 'Cosecha retirada de tus favoritos.');
              await cargarFavoritos();
            } catch (error) { remove.disabled = false; tell('actividad-status', error.message); }
          });
          card.append(title, details, remove); return card;
        });
        byId('actividad').replaceChildren(...cards);
        tell('actividad-status', items.length ? `${items.length} cosecha(s) guardada(s).` : 'Aún no guardas cosechas favoritas. Puedes agregarlas desde el catálogo.');
      } catch (error) { tell('actividad-status', error.message); }
    }
    byId('ver-favoritos').addEventListener('click', cargarFavoritos);
    byId('buyer-orders-link').addEventListener('click', async (event) => {
      event.preventDefault(); window.location.hash = '#cuenta-panel'; await cargarPedidos();
    });
    byId('buyer-orders-all').addEventListener('click', async (event) => {
      event.preventDefault(); window.location.hash = '#cuenta-panel'; await cargarPedidos();
    });
    byId('buyer-favorites-link').addEventListener('click', async (event) => {
      event.preventDefault(); window.location.hash = '#cuenta-panel'; await cargarFavoritos();
    });
    byId('buyer-conversations-link').addEventListener('click', async (event) => {
      event.preventDefault(); window.location.hash = '#cuenta-panel'; await cargarContactos();
    });
    byId('ver-notificaciones').addEventListener('click', async () => {
      vistaActividad = 'notificaciones';
      byId('actividad-titulo').textContent = 'Notificaciones';
      byId('buyer-chat-view').hidden = true;
      try {
        const items = await request('/notificaciones/mias');
        const cards = items.map((n) => { const card = document.createElement('article'); card.className = 'card'; const p = document.createElement('p'); p.textContent = n.mensaje; card.append(p); return card; });
        byId('actividad').replaceChildren(...cards);
        tell('actividad-status', items.length ? `${items.length} notificación(es).` : 'No tienes notificaciones nuevas.');
      }
      catch (error) { tell('actividad-status', error.message); }
    });
    function cambiarVistaAgricultor(vista) {
      document.body.dataset.farmerView = vista;
      document.querySelectorAll('#agricultor-panel [data-farmer-view]').forEach((element) => {
        element.hidden = element.dataset.farmerView !== vista;
      });
      byId('farmer-publish-view').hidden = !['publicar', 'fincas'].includes(vista);
      byId('farmer-publish-form').hidden = vista !== 'publicar';
      byId('farmer-farms-view').hidden = vista !== 'fincas';
    }
    async function cargarProductosAgricultor() {
      cambiarVistaAgricultor('productos');
      tell('farmer-products-status', 'Cargando tus cosechas…');
      try {
        const productos = await request('/productos/mias');
        const cards = productos.map((producto) => {
          const card = document.createElement('article'); card.className = 'card';
          const title = document.createElement('h3'); title.textContent = producto.nombre;
          const details = document.createElement('p');
          details.textContent = `${producto.categoria} · ${producto.municipio}`;
          const quantity = document.createElement('p');
          quantity.textContent = `${producto.cantidad_kg ?? 'Disponibilidad por confirmar'} kg · ${formatCop(producto.precio_por_kg)}/kg`;
          const remove = document.createElement('button');
          remove.type = 'button'; remove.className = 'secondary';
          remove.textContent = 'Eliminar publicación';
          remove.addEventListener('click', async () => {
            const confirmed = window.confirm(
              'La cosecha dejará de aparecer en el catálogo. Las reservas y conversaciones existentes se conservarán. ¿Deseas continuar?');
            if (!confirmed) return;
            remove.disabled = true;
            try {
              await request(`/productos/${producto.id}`, { method: 'DELETE' });
              await buscar();
              await cargarPanelAgricultor();
              await cargarProductosAgricultor();
              tell('farmer-products-status', 'Publicación retirada del catálogo. Se conservaron las reservas y conversaciones.');
            } catch (error) {
              tell('farmer-products-status', error.message);
              remove.disabled = false;
            }
          });
          card.append(title, details, quantity, remove);
          return card;
        });
        byId('farmer-products-list').replaceChildren(...cards);
        tell('farmer-products-status', productos.length
          ? `${productos.length} cosecha(s) publicada(s).`
          : 'No tienes cosechas activas en el catálogo.');
      } catch (error) {
        byId('farmer-products-list').replaceChildren();
        tell('farmer-products-status', error.message);
      }
    }
    async function cargarContactos() {
      vistaActividad = 'contactos';
      if (rol === 'COMPRADOR') {
        byId('actividad-titulo').textContent = 'Conversaciones';
        byId('buyer-chat-view').hidden = true;
      }
      try {
        const items = await request('/contactos/mias');
        const cards = items.map((item) => {
          const card = document.createElement('article'); card.className = 'card';
          const contraparte = rol === 'AGRICULTOR' ? item.comprador : item.agricultor;
          const title = document.createElement('h3'); title.textContent = `${contraparte} · ${item.producto}`;
          const message = document.createElement('p'); message.textContent = item.mensajeInicial;
          const meta = document.createElement('p'); meta.className = 'muted';
          meta.textContent = `Conversación iniciada ${new Date(item.recibidaEn).toLocaleString('es-CO')}`;
          const open = document.createElement('button'); open.textContent = 'Abrir conversación';
          open.onclick = () => abrirConversacion(item);
          card.append(title, message, meta, open); return card;
        });
        if (rol === 'AGRICULTOR') {
          cambiarVistaAgricultor('contactos');
          byId('farmer-contact-list').replaceChildren(...cards);
          byId('farmer-chat-view').hidden = true;
          tell('farmer-chat-status', items.length ? `${items.length} conversación(es).` : 'Aún no tienes mensajes de compradores.');
        } else {
          byId('actividad').replaceChildren(...cards);
          byId('buyer-chat-view').hidden = true;
          tell('actividad-status', items.length ? `${items.length} conversación(es).` : 'Aún no tienes conversaciones.');
        }
      } catch (error) {
        tell(rol === 'AGRICULTOR' ? 'farmer-chat-status' : 'actividad-status', error.message);
      }
    }
    async function abrirConversacion(contacto) {
      contactoActivo = contacto;
      const esAgricultor = rol === 'AGRICULTOR';
      const otherName = esAgricultor ? contacto.comprador : contacto.agricultor;
      const titleId = esAgricultor ? 'farmer-chat-title' : 'buyer-chat-title';
      const messagesId = esAgricultor ? 'farmer-chat-messages' : 'buyer-chat-messages';
      const chatId = esAgricultor ? 'farmer-chat-view' : 'buyer-chat-view';
      byId(titleId).textContent = `${otherName} · ${contacto.producto}`;
      byId(chatId).hidden = false;
      try {
        const messages = await request(`/contactos/${contacto.id}/mensajes`);
        byId(messagesId).replaceChildren(...messages.map((message) => {
          const bubble = document.createElement('article');
          bubble.className = `chat-message${message.remitenteId === userId ? ' own' : ''}`;
          const author = document.createElement('strong');
          author.textContent = message.remitenteId === userId ? 'Tú' : otherName;
          const text = document.createElement('p'); text.textContent = message.mensaje;
          const date = document.createElement('time'); date.textContent = new Date(message.enviadoEn).toLocaleString('es-CO');
          bubble.append(author, text, date); return bubble;
        }));
        byId(messagesId).scrollTop = byId(messagesId).scrollHeight;
      } catch (error) {
        tell(esAgricultor ? 'farmer-chat-status' : 'actividad-status', error.message);
      }
    }
    async function enviarMensajeChat(event) {
      event.preventDefault();
      const form = event.currentTarget;
      if (!contactoActivo) return;
      const button = form.querySelector('button'); button.disabled = true;
      try {
        await request(`/contactos/${contactoActivo.id}/mensajes`, {
          method: 'POST', body: JSON.stringify({ mensaje: form.elements.namedItem('mensaje').value.trim() })
        });
        form.reset(); await abrirConversacion(contactoActivo);
      } catch (error) {
        tell(rol === 'AGRICULTOR' ? 'farmer-chat-status' : 'actividad-status', error.message);
      } finally { button.disabled = false; }
    }
    byId('farmer-chat-form').addEventListener('submit', enviarMensajeChat);
    byId('buyer-chat-form').addEventListener('submit', enviarMensajeChat);
    const orderStages = [
      ['PENDIENTE', 'Reserva recibida'], ['CONFIRMADO', 'Confirmada'],
      ['PREPARANDO', 'En preparación'], ['EN_DESPACHO', 'Despacho programado'],
      ['EN_RUTA', 'En ruta'], ['ENTREGADO', 'Entregada']
    ];
    const orderLabels = Object.fromEntries(orderStages.map(([state, label]) => [state, label]));
    orderLabels.CANCELADO = 'Cancelada';
    function renderOrderProgress(order) {
      if (order.estado === 'CANCELADO') {
        const cancelled = document.createElement('p');
        cancelled.className = 'order-cancelled'; cancelled.textContent = 'Esta reserva fue cancelada.';
        return cancelled;
      }
      const current = orderStages.findIndex(([state]) => state === order.estado);
      const progress = document.createElement('ol'); progress.className = 'buyer-order-steps';
      progress.setAttribute('aria-label', `Seguimiento del pedido: ${orderLabels[order.estado] || order.estado}`);
      orderStages.forEach(([state, label], index) => {
        const step = document.createElement('li'); step.textContent = label;
        if (index < current) step.classList.add('is-complete');
        if (index === current) {
          step.classList.add('is-current'); step.setAttribute('aria-current', 'step');
        }
        progress.append(step);
      });
      return progress;
    }
    function crearTarjetaPedidoComprador(order) {
      const card = document.createElement('article'); card.className = 'card buyer-order-card';
      const head = document.createElement('div'); head.className = 'buyer-order-card-head';
      const title = document.createElement('h3'); title.textContent = `Pedido #${order.id}`;
      const badge = document.createElement('span'); badge.className = `order-state state-${order.estado.toLowerCase()}`;
      badge.textContent = orderLabels[order.estado] || order.estado.replaceAll('_', ' ');
      head.append(title, badge);
      const products = document.createElement('p'); products.className = 'buyer-order-products';
      products.textContent = order.productos.map((product) => `${product.nombre} · ${product.cantidadKg} kg`).join('  /  ');
      card.append(head, products, renderOrderProgress(order));
      if (order.creadoEn) {
        const created = document.createElement('p'); created.className = 'muted buyer-order-date';
        created.textContent = `Reserva realizada: ${new Date(order.creadoEn).toLocaleString('es-CO', { dateStyle: 'medium', timeStyle: 'short' })}`;
        card.append(created);
      }
      const detail = document.createElement('details'); detail.className = 'order-history';
      const summary = document.createElement('summary'); summary.textContent = 'Ver actualizaciones del agricultor';
      const history = document.createElement('div'); history.className = 'order-history-events';
      detail.append(summary, history);
      let historyLoaded = false;
      detail.addEventListener('toggle', async () => {
        if (!detail.open || historyLoaded) return;
        summary.textContent = 'Cargando actualizaciones…';
        try {
          const events = await request(`/reservas/${order.id}/trazabilidad`);
          const entries = events.map((event) => {
            const item = document.createElement('div'); item.className = 'order-history-event';
            const eventTitle = document.createElement('strong');
            eventTitle.textContent = orderLabels[event.estado] || event.estado.replaceAll('_', ' ');
            const description = document.createElement('p'); description.textContent = event.descripcion;
            const time = document.createElement('time'); time.dateTime = event.ocurridoEn;
            time.textContent = new Date(event.ocurridoEn).toLocaleString('es-CO', { dateStyle: 'medium', timeStyle: 'short' });
            item.append(eventTitle, description, time); return item;
          });
          if (!entries.length) {
            const empty = document.createElement('p'); empty.textContent = 'Todavía no hay novedades registradas para este pedido.';
            entries.push(empty);
          }
          history.replaceChildren(...entries); historyLoaded = true;
          summary.textContent = 'Actualizaciones del agricultor';
        } catch (error) {
          summary.textContent = 'No se pudieron cargar las actualizaciones';
          const retry = document.createElement('button'); retry.type = 'button'; retry.className = 'secondary';
          retry.textContent = 'Intentar de nuevo'; retry.addEventListener('click', () => {
            const replacement = crearTarjetaPedidoComprador(order);
            card.replaceWith(replacement);
            replacement.querySelector('.order-history').open = true;
          });
          history.replaceChildren(retry);
        }
      });
      card.append(detail); return card;
    }
    async function cargarResumenPedidos() {
      if (rol !== 'COMPRADOR') return;
      try {
        const orders = await request('/reservas/mias');
        const sorted = [...orders].sort((a, b) => new Date(b.creadoEn) - new Date(a.creadoEn));
        const latest = sorted.slice(0, 2).map(crearTarjetaPedidoComprador);
        if (!latest.length) {
          const empty = document.createElement('p'); empty.className = 'buyer-orders-empty';
          empty.textContent = 'Aún no tienes pedidos. Cuando reserves una cosecha, podrás seguir aquí cada actualización del agricultor.';
          latest.push(empty);
          tell('buyer-orders-status', 'Tus pedidos aparecerán aquí.');
        } else {
          tell('buyer-orders-status', `${orders.length} pedido(s) · actualizamos el estado automáticamente.`);
        }
        byId('buyer-orders-list').replaceChildren(...latest);
      } catch (error) { tell('buyer-orders-status', `No pudimos actualizar tus pedidos: ${error.message}`); }
    }
    async function cargarPedidos(vista = 'pedidos') {
      vistaActividad = rol === 'AGRICULTOR' ? vista : 'pedidos';
      if (rol === 'AGRICULTOR') cambiarVistaAgricultor(vista);
      const entregas = rol === 'AGRICULTOR' && vista === 'despachos';
      const statusId = rol === 'AGRICULTOR' ? (entregas ? 'farmer-deliveries-status' : 'farmer-orders-status') : 'actividad-status';
      const listId = rol === 'AGRICULTOR' ? (entregas ? 'farmer-deliveries-list' : 'farmer-orders-list') : 'actividad';
      if (rol === 'COMPRADOR') {
        byId('actividad-titulo').textContent = 'Reservas y pedidos';
        byId('buyer-chat-view').hidden = true;
      }
      try {
        const path = rol === 'AGRICULTOR' ? '/reservas/pendientes' : '/reservas/mias';
        const result = await request(path);
        const visibleStates = ['EN_DESPACHO', 'EN_RUTA', 'ENTREGADO'];
        const orders = rol === 'AGRICULTOR' && entregas
          ? result.filter((order) => visibleStates.includes(order.estado)) : result;
        const cards = orders.map((order) => {
          if (rol === 'COMPRADOR') return crearTarjetaPedidoComprador(order);
          const card = document.createElement('article'); card.className = 'card farmer-order-card';
          const heading = document.createElement('div'); heading.className = 'buyer-order-card-head';
          const title = document.createElement('h3'); title.textContent = `Pedido #${order.id}`;
          const state = document.createElement('span'); state.className = `order-state state-${order.estado.toLowerCase()}`;
          state.textContent = orderLabels[order.estado] || order.estado.replaceAll('_', ' ');
          const description = document.createElement('p');
          description.className = 'buyer-order-products';
          description.textContent = order.productos.map((p) => `${p.nombre}: ${p.cantidadKg} kg`).join(' · ');
          heading.append(title, state); card.append(heading, description);
          if (rol === 'AGRICULTOR') {
            const buyer = document.createElement('p'); buyer.className = 'muted';
            buyer.textContent = `Comprador: ${order.comprador || 'No disponible'}`;
            card.append(buyer);
          }
          const actions = document.createElement('div'); actions.className = 'actions';
          if (rol === 'AGRICULTOR' && order.estado === 'PENDIENTE') {
            const button = document.createElement('button'); button.textContent = 'Confirmar reserva';
            button.onclick = async () => { try { await request(`/reservas/${order.id}/confirmar`, { method: 'POST' }); tell(statusId, 'Reserva confirmada.'); await cargarPedidos(vista); } catch (error) { tell(statusId, error.message); } };
            actions.append(button);
          } else if (rol === 'AGRICULTOR' && order.estado === 'CONFIRMADO') {
            const button = document.createElement('button'); button.textContent = 'Iniciar preparación';
            button.onclick = async () => { try { await request(`/reservas/${order.id}/preparar`, { method: 'POST' }); tell(statusId, 'Preparación iniciada.'); await cargarPedidos(vista); } catch (error) { tell(statusId, error.message); } };
            actions.append(button);
          } else if (rol === 'AGRICULTOR' && order.estado === 'PREPARANDO') {
            const form = document.createElement('form'); form.className = 'dispatch-form';
            const dateLabel = document.createElement('label'); dateLabel.textContent = 'Fecha de despacho';
            const date = document.createElement('input'); date.type = 'date'; date.name = 'fecha_programada';
            date.min = todayInBogota(); date.value = date.min; date.required = true; dateLabel.append(date);
            const slotLabel = document.createElement('label'); slotLabel.textContent = 'Franja horaria';
            const slot = document.createElement('input'); slot.name = 'franjaHoraria'; slot.maxLength = 80;
            slot.placeholder = 'Ej. 8:00 a. m. – 12:00 p. m.'; slot.required = true; slotLabel.append(slot);
            const destinationLabel = document.createElement('label'); destinationLabel.textContent = 'Municipio de entrega';
            const destination = document.createElement('select'); destination.name = 'municipio_destino';
            destination.required = true;
            [['', 'Selecciona el municipio'], ['Dagua', 'Dagua'], ['Buga', 'Buga'], ['Tuluá', 'Tuluá']]
              .forEach(([value, label]) => {
                const option = document.createElement('option'); option.value = value;
                option.textContent = label; destination.append(option);
              });
            destinationLabel.append(destination);
            const routeLabel = document.createElement('label'); routeLabel.textContent = 'Ruta (opcional)';
            const route = document.createElement('input'); route.name = 'ruta'; route.maxLength = 300;
            route.placeholder = 'Vereda, recorrido o referencia'; routeLabel.append(route);
            const submit = document.createElement('button'); submit.textContent = 'Programar despacho';
            const feedback = document.createElement('p'); feedback.className = 'status dispatch-status';
            feedback.setAttribute('role', 'status');
            form.append(dateLabel, slotLabel, destinationLabel, routeLabel, submit, feedback);
            form.addEventListener('submit', async (event) => {
              event.preventDefault(); submit.disabled = true;
              try {
                await request('/despachos', { method: 'POST', body: JSON.stringify({
                  pedidoId: order.id,
                  fecha_programada: date.value,
                  franjaHoraria: slot.value.trim(),
                  municipio_destino: destination.value.trim(),
                  ruta: route.value.trim()
                }) });
                await cargarPedidos(vista);
                tell(statusId, 'Despacho programado. El paso siguiente es marcar la salida a ruta.');
              } catch (error) {
                feedback.textContent = error.status === 400
                  ? 'Revisa la fecha, la franja y el municipio de entrega.'
                  : `No se pudo programar el despacho: ${error.message}`;
                submit.disabled = false;
              }
            });
            card.append(form);
          } else if (rol === 'AGRICULTOR' && order.estado === 'EN_DESPACHO') {
            const nextStep = document.createElement('p'); nextStep.className = 'dispatch-next-step';
            nextStep.textContent = 'Despacho programado. Al entregar el pedido al transportador, registra la salida para avisar al comprador.';
            card.append(nextStep);
            const button = document.createElement('button'); button.textContent = 'Marcar salida a ruta';
            button.onclick = async () => { try { await request(`/despachos/${order.id}/en-ruta`, { method: 'PATCH' }); tell(statusId, 'Salida a ruta registrada.'); await cargarPedidos(vista); } catch (error) { tell(statusId, error.message); } };
            actions.append(button);
          } else if (rol === 'AGRICULTOR' && order.estado === 'EN_RUTA') {
            const nextStep = document.createElement('p'); nextStep.className = 'dispatch-next-step';
            nextStep.textContent = 'El comprador ve que el pedido va en camino. Marca la entrega cuando reciba la cosecha.';
            card.append(nextStep);
            const button = document.createElement('button'); button.textContent = 'Marcar entrega completada';
            button.onclick = async () => { try { await request(`/despachos/${order.id}/entregado`, { method: 'PATCH' }); tell(statusId, 'Entrega registrada y precio agregado a las estadísticas.'); await cargarPedidos(vista); } catch (error) { tell(statusId, error.message); } };
            actions.append(button);
          }
          card.append(actions); return card;
        });
        byId(listId).replaceChildren(...cards);
        if (orders.length === 0) tell(statusId, rol === 'COMPRADOR' ? 'Todavía no tienes reservas ni pedidos.' : entregas ? 'Aún no hay despachos programados ni entregas en curso.' : 'Todavía no tienes pedidos para gestionar. Cuando un comprador reserve una cosecha aparecerá aquí.');
        else if (rol === 'AGRICULTOR' && !entregas) {
          tell(statusId, `${orders.length} pedido(s). Completa el siguiente paso en cada tarjeta; el comprador verá cada cambio en su seguimiento.`);
        } else if (rol === 'AGRICULTOR') {
          tell(statusId, `${orders.length} despacho(s). Marca la salida a ruta y luego la entrega para actualizar al comprador.`);
        } else tell(statusId, `${orders.length} pedido(s) encontrado(s).`);
      } catch (error) { tell(statusId, error.message); }
    }
    byId('ver-pedidos').addEventListener('click', () => cargarPedidos('pedidos'));
    byId('ver-contactos').addEventListener('click', cargarContactos);
    window.setInterval(() => {
      if (token && rol === 'COMPRADOR' && document.body.dataset.view === 'catalogo'
        && !byId('buyer-orders-list').querySelector('details[open]')) cargarResumenPedidos();
      else if (token && rol === 'COMPRADOR' && vistaActividad === 'pedidos'
        && !byId('actividad').querySelector('details[open]')) cargarPedidos();
      if (token && contactoActivo && !byId(rol === 'AGRICULTOR' ? 'farmer-chat-view' : 'buyer-chat-view').hidden) {
        abrirConversacion(contactoActivo);
      }
    }, 15000);
    byId('reporte-form').addEventListener('submit', async (event) => {
      event.preventDefault();
      await cargarReporteAdmin();
    });
    async function cargarReporteAdmin() {
      const fields = byId('reporte-form').elements;
      if (!fields.namedItem('desde').value || !fields.namedItem('hasta').value) {
        const hasta = todayInBogota();
        const inicio = new Date(`${hasta}T12:00:00-05:00`);
        inicio.setDate(inicio.getDate() - 29);
        fields.namedItem('desde').value = inicio.toISOString().slice(0, 10);
        fields.namedItem('hasta').value = hasta;
      }
      const { desde, hasta } = formData(byId('reporte-form'));
      try {
        const report = await request(`/admin/reportes/actividad?desde=${encodeURIComponent(desde)}&hasta=${encodeURIComponent(hasta)}`);
        byId('admin-user-count').textContent = String(report.usuariosRegistrados);
        byId('admin-harvest-count').textContent = String(report.ofertasPublicadas);
        byId('admin-farmer-count').textContent = '—';
        byId('admin-client-count').textContent = '—';
        tell('reporte-status', `Del ${report.desde} al ${report.hasta}: ${report.usuariosRegistrados} usuarios, ${report.ofertasPublicadas} cosechas y ${report.contactosRegistrados} contactos.`);
      } catch (error) { tell('reporte-status', error.message); }
    }
    document.querySelectorAll('[data-dashboard-action]').forEach((link) => link.addEventListener('click', async (event) => {
      if (rol !== 'AGRICULTOR') return;
      event.preventDefault();
      const action = link.dataset.dashboardAction;
      if (action === 'contactos') await cargarContactos();
      else if (action === 'productos') await cargarProductosAgricultor();
      else if (action === 'pedidos' || action === 'despachos') await cargarPedidos(action);
      else if (['resumen', 'publicar', 'fincas'].includes(action)) cambiarVistaAgricultor(action);
      else if (action === 'catalogo') {
        window.location.hash = '#catalogo-seccion';
        return;
      }
      else return;
      byId('agricultor-panel').scrollIntoView({ behavior: 'smooth', block: 'start' });
    }));
    buscar();

}

cargarVistas();
