'use strict';
/*
 * Interfaz web de la API Biblioteca.
 * Consume con fetch() los endpoints REST del mismo proyecto: /libros, /revistas, /materiales, /socios y /prestamos.
 * Las rutas son relativas: funciona en el puerto en que corra la aplicación.
 * Las validaciones las hace la API; aquí solo se muestran sus mensajes (ErrorRespuesta: mensaje y errores).
 */

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => [...document.querySelectorAll(selector)];

/** Escapa el texto antes de insertarlo como HTML (evita inyección de código). */
const esc = (valor) => String(valor ?? '').replace(/[&<>"']/g,
    (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c]);
const pesos = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 });
const fecha = (iso) => {
    if (!iso) return '—';
    const [anio, mes, dia] = iso.split('-');
    return `${dia}/${mes}/${anio}`;
};
const normalizar = (texto) => String(texto ?? '').toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '');

const MAXIMO_PRESTAMOS = 3;
const MULTA_POR_TIPO = { LIBRO: 1000, REVISTA: 500 };
const DIAS_POR_TIPO = { LIBRO: 15, REVISTA: 3 };
const VISTAS = { resumen: 'Resumen', libros: 'Libros', revistas: 'Revistas', socios: 'Socios', prestamos: 'Préstamos' };

const estado = { libros: [], revistas: [], socios: [], prestamos: [], filtroPrestamos: 'todos' };

/* ======================= Comunicación con la API ======================= */

class ErrorApi extends Error {
    constructor(mensaje, errores = {}, codigo = 0) {
        super(mensaje);
        this.errores = errores;
        this.codigo = codigo;
    }
}

async function api(metodo, ruta, cuerpo) {
    const opciones = { method: metodo, headers: { Accept: 'application/json' } };
    if (cuerpo !== undefined) {
        opciones.headers['Content-Type'] = 'application/json';
        opciones.body = JSON.stringify(cuerpo);
    }
    let respuesta;
    try {
        respuesta = await fetch(ruta, opciones);
    } catch {
        marcarConexion(false);
        throw new ErrorApi('No hay conexión con la API. ¿Está corriendo la aplicación?');
    }
    marcarConexion(true);
    if (respuesta.status === 204) return null;
    const datos = await respuesta.json().catch(() => null);
    if (!respuesta.ok) {
        throw new ErrorApi(datos?.mensaje || `Error ${respuesta.status}`, datos?.errores || {}, respuesta.status);
    }
    return datos;
}

function marcarConexion(ok) {
    const indicador = $('#estado-api');
    indicador.className = `estado-api ${ok ? 'ok' : 'error'}`;
    indicador.textContent = ok ? '● API conectada' : '● Sin conexión';
}

async function cargarTodo() {
    try {
        const [libros, revistas, socios, prestamos] = await Promise.all([
            api('GET', '/libros'), api('GET', '/revistas'), api('GET', '/socios'), api('GET', '/prestamos')]);
        Object.assign(estado, { libros, revistas, socios, prestamos });
        pintarTodo();
    } catch (error) {
        aviso(error.message, 'error');
    }
}

/* ======================= Avisos y confirmaciones ======================= */

function aviso(texto, tipo = 'exito') {
    const toast = document.createElement('div');
    toast.className = `toast ${tipo}`;
    toast.textContent = texto;
    $('#avisos').append(toast);
    setTimeout(() => toast.classList.add('salir'), 4000);
    setTimeout(() => toast.remove(), 4500);
}

function confirmar(titulo, texto, boton, peligro = false) {
    return new Promise((resolver) => {
        const dialogo = $('#dialogo-confirmar');
        $('#confirmar-titulo').textContent = titulo;
        $('#confirmar-texto').textContent = texto;
        const si = $('#confirmar-si');
        si.textContent = boton;
        si.className = `btn ${peligro ? 'peligro' : 'primario'}`;
        dialogo.returnValue = '';
        dialogo.addEventListener('close', () => resolver(dialogo.returnValue === 'si'), { once: true });
        dialogo.showModal();
    });
}

/* ======================= Pintar tablas ======================= */

/** Tabla con etiquetas por celda: en el celular cada fila se ve como una tarjeta. */
function tabla(columnas, filas, vacio) {
    if (filas.length === 0) return `<div class="vacio">${esc(vacio)}</div>`;
    const cabecera = columnas.map((c) => `<th>${esc(c)}</th>`).join('');
    const cuerpo = filas.map((celdas) => `<tr>${celdas.map((html, i) => {
        const clase = i === 0 ? ' class="principal"' : '';
        return `<td${clase} data-label="${esc(columnas[i])}">${html}</td>`;
    }).join('')}</tr>`).join('');
    return `<table class="datos"><thead><tr>${cabecera}</tr></thead><tbody>${cuerpo}</tbody></table>`;
}

const insigniaDisponible = (m) => (m.disponible
    ? '<span class="badge verde">Disponible</span>'
    : '<span class="badge ambar">Prestado</span>');

function insigniaPrestamo(p) {
    if (p.estado === 'DEVUELTO') return '<span class="badge gris">Devuelto</span>';
    if (p.estado === 'VENCIDO') return '<span class="badge rojo">Vencido</span>';
    return '<span class="badge verde">Activo</span>';
}

/** Multa: si ya se devolvió, la que calculó la API; si sigue activo, una estimación con los días de retraso. */
function multaDe(p) {
    if (p.estado === 'DEVUELTO') return p.multa;
    const material = [...estado.libros, ...estado.revistas].find((m) => m.id === p.materialId);
    const porDia = material?.multaPorDia ?? MULTA_POR_TIPO[p.materialTipo] ?? 0;
    return p.diasRetraso * porDia;
}

function celdaMulta(p) {
    const multa = multaDe(p);
    if (multa <= 0) return '<span class="badge gris">Sin multa</span>';
    const nota = p.estado === 'DEVUELTO' ? 'cobrada' : 'estimada';
    return `<b>${pesos.format(multa)}</b><small>${p.diasRetraso} día(s) · ${nota}</small>`;
}

const botonesRegistro = (tipo, id) => `<div class="acciones">
    <button type="button" class="mini" data-accion="editar" data-tipo="${tipo}" data-id="${id}">Editar</button>
    <button type="button" class="mini peligro" data-accion="eliminar" data-tipo="${tipo}" data-id="${id}">Eliminar</button></div>`;

const botonDevolver = (p) => (p.estado === 'DEVUELTO' ? ''
    : `<button type="button" class="mini accion" data-accion="devolver" data-id="${p.id}">Registrar devolución</button>`);

const activos = () => estado.prestamos.filter((p) => p.estado !== 'DEVUELTO');
const activosDeSocio = (socioId) => activos().filter((p) => p.socioId === socioId).length;

function pintarResumen() {
    const disponibles = (lista) => {
        const n = lista.filter((m) => m.disponible).length;
        return `${n} disponible${n === 1 ? '' : 's'}`;
    };
    const prestamosActivos = activos();
    const vencidos = prestamosActivos.filter((p) => p.estado === 'VENCIDO').length;
    $('#k-libros').textContent = estado.libros.length;
    $('#k-libros-sub').textContent = disponibles(estado.libros);
    $('#k-revistas').textContent = estado.revistas.length;
    $('#k-revistas-sub').textContent = disponibles(estado.revistas);
    $('#k-socios').textContent = estado.socios.length;
    $('#k-socios-sub').textContent = `${new Set(prestamosActivos.map((p) => p.socioId)).size} con préstamos`;
    $('#k-prestamos').textContent = prestamosActivos.length;
    $('#k-prestamos-sub').textContent = vencidos ? `${vencidos} vencido(s)` : 'ninguno vencido';

    const ordenados = [...prestamosActivos].sort((a, b) => a.fechaLimite.localeCompare(b.fechaLimite));
    $('#tabla-activos').innerHTML = tabla(['Material', 'Socio', 'Fecha límite', 'Estado', 'Multa', ''],
        ordenados.map((p) => [
            `<b>${esc(p.materialTitulo)}</b><small>${esc(p.materialTipo === 'LIBRO' ? 'Libro' : 'Revista')}</small>`,
            esc(p.socioNombre), fecha(p.fechaLimite), insigniaPrestamo(p), celdaMulta(p),
            `<div class="acciones"><button type="button" class="mini accion" data-accion="devolver" data-id="${p.id}">Devolver</button></div>`]),
        'No hay préstamos activos. Registra uno desde la sección Préstamos.');
}

function pintarMateriales(tipo) {
    const plural = tipo === 'libro' ? 'libros' : 'revistas';
    const texto = normalizar($(`#buscar-${plural}`).value);
    const filtro = $(`#filtro-${plural}`).value;
    const lista = estado[plural].filter((m) => {
        const coincide = normalizar(`${m.titulo} ${m.autor ?? ''} ${m.isbn ?? ''} ${m.numeroEdicion ?? ''}`).includes(texto);
        const porEstado = filtro === 'todos' || (filtro === 'disponibles') === m.disponible;
        return coincide && porEstado;
    }).sort((a, b) => a.titulo.localeCompare(b.titulo));

    const html = tipo === 'libro'
        ? tabla(['Título', 'Autor', 'ISBN', 'Año', 'Estado', ''], lista.map((l) => [
            `<b>${esc(l.titulo)}</b><small>Préstamo de ${l.diasMaximoPrestamo} días · ${pesos.format(l.multaPorDia)}/día de multa</small>`,
            esc(l.autor), esc(l.isbn), l.anioPublicacion, insigniaDisponible(l), botonesRegistro('libro', l.id)]),
        'No hay libros que coincidan.')
        : tabla(['Título', 'Edición', 'Año', 'Estado', ''], lista.map((r) => [
            `<b>${esc(r.titulo)}</b><small>Préstamo de ${r.diasMaximoPrestamo} días · ${pesos.format(r.multaPorDia)}/día de multa</small>`,
            `N.º ${r.numeroEdicion}`, r.anioPublicacion, insigniaDisponible(r), botonesRegistro('revista', r.id)]),
        'No hay revistas que coincidan.');
    $(`#tabla-${plural}`).innerHTML = html;
}

function pintarSocios() {
    const texto = normalizar($('#buscar-socios').value);
    const lista = estado.socios
        .filter((s) => normalizar(`${s.nombre} ${s.documento} ${s.correo}`).includes(texto))
        .sort((a, b) => a.nombre.localeCompare(b.nombre));
    $('#tabla-socios').innerHTML = tabla(['Nombre', 'Documento', 'Correo', 'Préstamos activos', ''], lista.map((s) => {
        const n = activosDeSocio(s.id);
        const color = n >= MAXIMO_PRESTAMOS ? 'ambar' : n > 0 ? 'azul' : 'gris';
        return [`<b>${esc(s.nombre)}</b>`, esc(s.documento), esc(s.correo),
            `<span class="badge ${color}">${n} / ${MAXIMO_PRESTAMOS}</span>`,
            `<div class="acciones">
                <button type="button" class="mini" data-accion="historial" data-id="${s.id}">Historial</button>
                <button type="button" class="mini" data-accion="editar" data-tipo="socio" data-id="${s.id}">Editar</button>
                <button type="button" class="mini peligro" data-accion="eliminar" data-tipo="socio" data-id="${s.id}">Eliminar</button></div>`];
    }), 'No hay socios que coincidan.');
}

function pintarPrestamos() {
    // Desplegables del formulario (conservan lo que estaba elegido)
    const selSocio = $('#sel-socio');
    const selMaterial = $('#sel-material');
    const socioElegido = selSocio.value;
    const materialElegido = selMaterial.value;
    selSocio.innerHTML = '<option value="">— Elige un socio —</option>' + [...estado.socios]
        .sort((a, b) => a.nombre.localeCompare(b.nombre))
        .map((s) => {
            const n = activosDeSocio(s.id);
            return `<option value="${s.id}">${esc(s.nombre)} · ${n}/${MAXIMO_PRESTAMOS} préstamos${n >= MAXIMO_PRESTAMOS ? ' (tope)' : ''}</option>`;
        }).join('');
    const grupo = (titulo, lista) => {
        const libres = lista.filter((m) => m.disponible).sort((a, b) => a.titulo.localeCompare(b.titulo));
        if (libres.length === 0) return '';
        return `<optgroup label="${titulo}">${libres.map((m) =>
            `<option value="${m.id}">${esc(m.titulo)} (${m.diasMaximoPrestamo} días)</option>`).join('')}</optgroup>`;
    };
    selMaterial.innerHTML = '<option value="">— Elige un material —</option>'
        + grupo('Libros', estado.libros) + grupo('Revistas', estado.revistas);
    selSocio.value = estado.socios.some((s) => String(s.id) === socioElegido) ? socioElegido : '';
    selMaterial.value = [...selMaterial.options].some((o) => o.value === materialElegido) ? materialElegido : '';
    actualizarVistaPrevia();

    // Historial
    $$('#filtro-prestamos button').forEach((b) => b.classList.toggle('activo', b.dataset.filtro === estado.filtroPrestamos));
    const lista = estado.prestamos
        .filter((p) => estado.filtroPrestamos === 'todos' || p.estado === estado.filtroPrestamos)
        .sort((a, b) => b.id - a.id);
    $('#tabla-prestamos').innerHTML = tabla(['Material', 'Socio', 'Prestado', 'Límite', 'Estado', 'Multa', ''],
        lista.map((p) => [
            `<b>${esc(p.materialTitulo)}</b><small>#${p.id} · ${p.materialTipo === 'LIBRO' ? 'Libro' : 'Revista'}</small>`,
            esc(p.socioNombre), fecha(p.fechaPrestamo),
            p.fechaDevolucion ? `${fecha(p.fechaLimite)}<small>Devuelto: ${fecha(p.fechaDevolucion)}</small>` : fecha(p.fechaLimite),
            insigniaPrestamo(p), celdaMulta(p), `<div class="acciones">${botonDevolver(p)}</div>`]),
        'No hay préstamos en este filtro.');
}

function actualizarVistaPrevia() {
    const caja = $('#vista-previa');
    const socio = estado.socios.find((s) => String(s.id) === $('#sel-socio').value);
    const material = [...estado.libros, ...estado.revistas].find((m) => String(m.id) === $('#sel-material').value);
    caja.classList.remove('alerta');
    if (!socio || !material) {
        caja.textContent = 'Elige un socio y un material para ver las condiciones del préstamo.';
        return;
    }
    const dias = material.diasMaximoPrestamo ?? DIAS_POR_TIPO[material.tipo];
    const limite = new Date();
    limite.setDate(limite.getDate() + dias);
    const n = activosDeSocio(socio.id);
    let html = `<b>${esc(material.titulo)}</b> para <b>${esc(socio.nombre)}</b><br>
        Plazo: ${dias} días · devolver a más tardar el <b>${limite.toLocaleDateString('es-CO')}</b><br>
        Multa por retraso: ${pesos.format(material.multaPorDia)} por día`;
    if (n >= MAXIMO_PRESTAMOS) {
        caja.classList.add('alerta');
        html += `<br>⚠ Este socio ya tiene ${n} préstamos activos: la API rechazará el préstamo.`;
    }
    caja.innerHTML = html;
}

function pintarTodo() {
    pintarResumen();
    pintarMateriales('libro');
    pintarMateriales('revista');
    pintarSocios();
    pintarPrestamos();
}

/* ======================= Formularios (crear y editar) ======================= */

const FORMULARIOS = {
    libro: {
        nombre: 'libro', genero: 'o', ruta: '/libros', lista: 'libros',
        campos: [
            { nombre: 'titulo', etiqueta: 'Título', tipo: 'text', ejemplo: 'Cien años de soledad' },
            { nombre: 'autor', etiqueta: 'Autor', tipo: 'text', ejemplo: 'Gabriel García Márquez' },
            { nombre: 'isbn', etiqueta: 'ISBN', tipo: 'text', ejemplo: '978-0000000011', ayuda: 'Entre 10 y 17 caracteres: dígitos, guiones o X' },
            { nombre: 'anioPublicacion', etiqueta: 'Año de publicación', tipo: 'number', ejemplo: '1967' },
        ],
    },
    revista: {
        nombre: 'revista', genero: 'a', ruta: '/revistas', lista: 'revistas',
        campos: [
            { nombre: 'titulo', etiqueta: 'Título', tipo: 'text', ejemplo: 'Tecnología al Día' },
            { nombre: 'anioPublicacion', etiqueta: 'Año de publicación', tipo: 'number', ejemplo: '2025' },
            { nombre: 'numeroEdicion', etiqueta: 'Número de edición', tipo: 'number', ejemplo: '45' },
        ],
    },
    socio: {
        nombre: 'socio', genero: 'o', ruta: '/socios', lista: 'socios',
        campos: [
            { nombre: 'nombre', etiqueta: 'Nombre completo', tipo: 'text', ejemplo: 'Ana Gómez' },
            { nombre: 'documento', etiqueta: 'Documento', tipo: 'text', ejemplo: '1001001001', ayuda: 'Entre 6 y 12 dígitos' },
            { nombre: 'correo', etiqueta: 'Correo', tipo: 'email', ejemplo: 'ana.gomez@correo.com' },
        ],
    },
};

let edicion = null;

function abrirFormulario(tipo, registro) {
    const def = FORMULARIOS[tipo];
    edicion = { tipo, id: registro?.id ?? null };
    $('#form-titulo').textContent = `${registro ? 'Editar' : 'Nuev' + def.genero} ${def.nombre}`;
    $('#form-guardar').textContent = registro ? 'Guardar cambios' : 'Crear';
    $('#form-campos').innerHTML = def.campos.map((c) => `
        <label class="campo" data-campo="${c.nombre}">
            <span>${esc(c.etiqueta)}</span>
            <input name="${c.nombre}" type="${c.tipo}" value="${esc(registro?.[c.nombre] ?? '')}"
                   placeholder="${esc(c.ejemplo)}" ${c.tipo === 'number' ? 'inputmode="numeric"' : ''} autocomplete="off">
            ${c.ayuda ? `<small class="ayuda">${esc(c.ayuda)}</small>` : ''}
            <small class="error-campo"></small>
        </label>`).join('');
    $('#dialogo-form').showModal();
    $('#form-campos input').focus();
}

function mostrarErroresDeCampos(errores) {
    $$('#form-campos .campo').forEach((campo) => {
        const mensaje = errores[campo.dataset.campo] || '';
        campo.classList.toggle('con-error', Boolean(mensaje));
        campo.querySelector('.error-campo').textContent = mensaje;
    });
}

async function guardarFormulario(evento) {
    evento.preventDefault();
    const def = FORMULARIOS[edicion.tipo];
    const formulario = $('#form-registro');
    const cuerpo = {};
    def.campos.forEach((c) => {
        const valor = formulario.elements[c.nombre].value.trim();
        cuerpo[c.nombre] = c.tipo === 'number' ? (valor === '' ? null : Number(valor)) : valor;
    });
    const boton = $('#form-guardar');
    boton.disabled = true;
    mostrarErroresDeCampos({});
    try {
        if (edicion.id) {
            await api('PUT', `${def.ruta}/${edicion.id}`, cuerpo);
        } else {
            await api('POST', def.ruta, cuerpo);
        }
        $('#dialogo-form').close();
        const nombre = def.nombre[0].toUpperCase() + def.nombre.slice(1);
        aviso(`${nombre} ${edicion.id ? 'actualizad' : 'cread'}${def.genero} correctamente`);
        await cargarTodo();
    } catch (error) {
        mostrarErroresDeCampos(error.errores || {});
        aviso(error.message, 'error');
    } finally {
        boton.disabled = false;
    }
}

/* ======================= Acciones ======================= */

function buscarRegistro(tipo, id) {
    return estado[FORMULARIOS[tipo].lista].find((r) => r.id === id);
}

async function eliminar(tipo, id) {
    const def = FORMULARIOS[tipo];
    const registro = buscarRegistro(tipo, id);
    const nombre = registro.titulo || registro.nombre;
    const ok = await confirmar(`Eliminar ${def.nombre}`, `¿Seguro que quieres eliminar "${nombre}"? Esta acción no se puede deshacer.`, 'Eliminar', true);
    if (!ok) return;
    try {
        await api('DELETE', `${def.ruta}/${id}`);
        aviso(`"${nombre}" se eliminó`);
        await cargarTodo();
    } catch (error) {
        aviso(error.message, 'error');
    }
}

async function devolver(id) {
    const p = estado.prestamos.find((x) => x.id === id);
    const ok = await confirmar('Registrar devolución', `¿${p.socioNombre} devuelve "${p.materialTitulo}"?`, 'Registrar devolución');
    if (!ok) return;
    try {
        const resultado = await api('PUT', `/prestamos/${id}/devolucion`);
        if (resultado.multa > 0) {
            aviso(`Devolución registrada con ${resultado.diasRetraso} día(s) de retraso. Multa: ${pesos.format(resultado.multa)}`, 'info');
        } else {
            aviso('Devolución registrada a tiempo, sin multa');
        }
        await cargarTodo();
    } catch (error) {
        aviso(error.message, 'error');
    }
}

async function verHistorial(id) {
    const socio = estado.socios.find((s) => s.id === id);
    $('#historial-titulo').textContent = `Historial de ${socio.nombre}`;
    $('#historial-contenido').innerHTML = '<div class="vacio">Cargando…</div>';
    $('#dialogo-historial').showModal();
    try {
        const prestamos = await api('GET', `/socios/${id}/prestamos`);
        $('#historial-contenido').innerHTML = tabla(['Material', 'Prestado', 'Límite', 'Estado', 'Multa'],
            prestamos.map((p) => [`<b>${esc(p.materialTitulo)}</b>`, fecha(p.fechaPrestamo), fecha(p.fechaLimite),
                insigniaPrestamo(p), celdaMulta(p)]),
            'Este socio todavía no tiene préstamos.');
    } catch (error) {
        $('#historial-contenido').innerHTML = `<div class="vacio">${esc(error.message)}</div>`;
    }
}

async function registrarPrestamo(evento) {
    evento.preventDefault();
    const socioId = Number($('#sel-socio').value) || null;
    const materialId = Number($('#sel-material').value) || null;
    const boton = $('#btn-prestar');
    boton.disabled = true;
    try {
        const p = await api('POST', '/prestamos', { socioId, materialId });
        aviso(`Préstamo registrado: "${p.materialTitulo}" para ${p.socioNombre}, hasta el ${fecha(p.fechaLimite)}`);
        $('#sel-material').value = '';
        await cargarTodo();
    } catch (error) {
        const detalle = Object.values(error.errores || {}).join(' · ');
        aviso(detalle ? `${error.message}: ${detalle}` : error.message, 'error');
    } finally {
        boton.disabled = false;
    }
}

/* ======================= Navegación y eventos ======================= */

function mostrarVista(nombre) {
    const vista = VISTAS[nombre] ? nombre : 'resumen';
    $$('.vista').forEach((v) => { v.hidden = v.id !== `vista-${vista}`; });
    $$('.menu button').forEach((b) => b.classList.toggle('activo', b.dataset.vista === vista));
    $('#titulo-vista').textContent = VISTAS[vista];
    if (location.hash !== `#${vista}`) history.replaceState(null, '', `#${vista}`);
    window.scrollTo(0, 0);
}

document.addEventListener('click', (evento) => {
    const boton = evento.target.closest('button, [data-ir]');
    if (!boton) return;
    if (boton.dataset.vista) mostrarVista(boton.dataset.vista);
    if (boton.dataset.ir) mostrarVista(boton.dataset.ir);
    if (boton.hasAttribute('data-cerrar')) boton.closest('dialog').close();
    if (boton.dataset.filtro) {
        estado.filtroPrestamos = boton.dataset.filtro;
        pintarPrestamos();
    }
    const id = Number(boton.dataset.id);
    switch (boton.dataset.accion) {
        case 'nuevo': abrirFormulario(boton.dataset.tipo); break;
        case 'editar': abrirFormulario(boton.dataset.tipo, buscarRegistro(boton.dataset.tipo, id)); break;
        case 'eliminar': eliminar(boton.dataset.tipo, id); break;
        case 'devolver': devolver(id); break;
        case 'historial': verHistorial(id); break;
        default: break;
    }
});

['libros', 'revistas'].forEach((plural) => {
    const tipo = plural === 'libros' ? 'libro' : 'revista';
    $(`#buscar-${plural}`).addEventListener('input', () => pintarMateriales(tipo));
    $(`#filtro-${plural}`).addEventListener('change', () => pintarMateriales(tipo));
});
$('#buscar-socios').addEventListener('input', pintarSocios);
$('#sel-socio').addEventListener('change', actualizarVistaPrevia);
$('#sel-material').addEventListener('change', actualizarVistaPrevia);
$('#form-prestamo').addEventListener('submit', registrarPrestamo);
$('#form-registro').addEventListener('submit', guardarFormulario);
$('#refrescar').addEventListener('click', async () => { await cargarTodo(); aviso('Datos actualizados'); });
window.addEventListener('hashchange', () => mostrarVista(location.hash.slice(1)));

// Los contadores se refrescan solos cada 30 s mientras la pestaña está visible y no hay una ventana abierta
setInterval(() => {
    if (document.visibilityState === 'visible' && !document.querySelector('dialog[open]')) cargarTodo();
}, 30000);

mostrarVista(location.hash.slice(1));
cargarTodo();
