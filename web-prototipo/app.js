'use strict';

/*
 * Prototipo de la vista "Disponibilidad de laboratorios" (CU-01) y solicitud de reserva (CU-02).
 * Los datos son de ejemplo. En el sistema real, las funciones obtenerLaboratorios() y
 * obtenerHorarios() harán fetch() a la API REST (GET /api/laboratorios y
 * GET /api/laboratorios/{id}/disponibilidad?fecha=...), y confirmar() hará POST /api/reservas.
 */

const HORA_INICIO = 7;
const HORA_FIN = 22;

const LABORATORIOS = [
  { id: 1, codigo: 'LAB-01', nombre: 'Laboratorio de Circuitos Eléctricos', ubicacion: 'Pabellón A, piso 1', capacidad: 24 },
  { id: 2, codigo: 'LAB-02', nombre: 'Laboratorio de Electrónica Digital', ubicacion: 'Pabellón A, piso 2', capacidad: 20 },
  { id: 3, codigo: 'LAB-03', nombre: 'Laboratorio de Telecomunicaciones', ubicacion: 'Pabellón B, piso 1', capacidad: 18 },
];

/** Reservas propias hechas en esta sesión: clave "labId|fecha|hora". */
const pendientes = new Map();
let seleccion = null; // { lab, fecha, hora }

const $ = (id) => document.getElementById(id);
const selLab = $('laboratorio');
const inpFecha = $('fecha');

function obtenerLaboratorios() {
  return LABORATORIOS;
}

/** Ocupación determinista de ejemplo, para que la misma consulta dé siempre lo mismo. */
function estaOcupado(labId, fecha, hora) {
  const semilla = [...`${labId}${fecha}`].reduce((a, c) => (a * 31 + c.charCodeAt(0)) >>> 0, 7);
  return ((semilla + hora * 17) % 5) < 2;
}

function obtenerHorarios(labId, fecha) {
  const lista = [];
  for (let h = HORA_INICIO; h < HORA_FIN; h++) {
    const clave = `${labId}|${fecha}|${h}`;
    let estado = estaOcupado(labId, fecha, h) ? 'ocupado' : 'libre';
    if (pendientes.has(clave)) estado = 'pendiente';
    lista.push({ hora: h, estado });
  }
  return lista;
}

const dosDigitos = (n) => String(n).padStart(2, '0');
const rango = (h) => `${dosDigitos(h)}:00 – ${dosDigitos(h + 1)}:00`;
const hoyISO = () => {
  const d = new Date();
  return `${d.getFullYear()}-${dosDigitos(d.getMonth() + 1)}-${dosDigitos(d.getDate())}`;
};
const fechaLegible = (iso) => {
  const [a, m, d] = iso.split('-').map(Number);
  return new Date(a, m - 1, d).toLocaleDateString('es-PE', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
};

function mostrarError(texto) {
  const p = $('error-consulta');
  p.textContent = texto;
  p.hidden = !texto;
}

function mostrarMensaje(texto) {
  const p = $('mensaje-global');
  p.textContent = texto;
  p.hidden = !texto;
}

function pintarHorarios() {
  const { lab, fecha } = seleccion;
  const cuerpo = $('horarios');
  cuerpo.replaceChildren();

  for (const { hora, estado } of obtenerHorarios(lab.id, fecha)) {
    const tr = document.createElement('tr');

    const tdHora = document.createElement('td');
    tdHora.textContent = rango(hora);

    const tdEstado = document.createElement('td');
    const chip = document.createElement('span');
    chip.className = `chip chip--${estado}`;
    chip.textContent = estado === 'libre' ? 'Libre' : estado === 'ocupado' ? 'Ocupado' : 'Pendiente';
    tdEstado.append(chip);

    const tdAccion = document.createElement('td');
    if (estado === 'libre') {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = 'boton boton--chico';
      b.textContent = 'Solicitar';
      b.setAttribute('aria-label', `Solicitar reserva de ${rango(hora)}`);
      b.addEventListener('click', () => abrirConfirmacion(hora));
      tdAccion.append(b);
    }
    tr.append(tdHora, tdEstado, tdAccion);
    cuerpo.append(tr);
  }
}

function consultar(evento) {
  evento.preventDefault();
  mostrarMensaje('');
  mostrarError('');

  const lab = obtenerLaboratorios().find((l) => l.id === Number(selLab.value));
  const fecha = inpFecha.value;

  if (!lab || !fecha) {
    mostrarError('Elige un laboratorio y una fecha.');
    return;
  }
  if (fecha < hoyISO()) {
    mostrarError('La fecha ya pasó. Elige hoy o una fecha posterior.'); // flujo alternativo 2b
    return;
  }

  seleccion = { lab, fecha };
  $('titulo-resultado').textContent = `${lab.codigo} · ${lab.nombre}`;
  $('detalle-lab').textContent = `${lab.ubicacion} · Capacidad: ${lab.capacidad} · ${fechaLegible(fecha)}`;
  $('resultado').hidden = false;
  pintarHorarios();
}

function abrirConfirmacion(hora) {
  seleccion.hora = hora;
  $('c-lab').textContent = `${seleccion.lab.codigo} · ${seleccion.lab.nombre}`;
  $('c-fecha').textContent = fechaLegible(seleccion.fecha);
  $('c-hora').textContent = rango(hora);
  $('confirmar').returnValue = '';
  $('confirmar').showModal();
}

function confirmar() {
  const { lab, fecha, hora } = seleccion;
  pendientes.set(`${lab.id}|${fecha}|${hora}`, true);

  const lista = $('lista-solicitudes');
  lista.querySelector('.vacio')?.remove();
  const li = document.createElement('li');
  const info = document.createElement('span');
  info.textContent = `${lab.codigo} · ${fechaLegible(fecha)} · ${rango(hora)}`;
  const chip = document.createElement('span');
  chip.className = 'chip chip--pendiente';
  chip.textContent = 'Pendiente';
  li.append(info, chip);
  lista.append(li);

  pintarHorarios();
  mostrarMensaje('Tu solicitud quedó registrada como pendiente. El encargado la revisará.');
}

function iniciar() {
  for (const l of obtenerLaboratorios()) {
    selLab.add(new Option(`${l.codigo} · ${l.nombre}`, l.id));
  }
  inpFecha.min = hoyISO();
  inpFecha.value = hoyISO();

  $('form-consulta').addEventListener('submit', consultar);
  $('confirmar').addEventListener('close', (e) => {
    if (e.target.returnValue === 'confirmar') confirmar();
  });
}

iniciar();
