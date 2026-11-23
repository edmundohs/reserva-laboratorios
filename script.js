/* ReservaLab - Semana 12
   Prototipo aislado de frontend. Sin autenticación real, API ni base de datos.
   No guardar información sensible en localStorage. El backend es quien
   debe validar permisos, fechas y conflictos entre reservas concurrentes.
*/
'use strict';

const LABORATORIOS = [
  { id: 1, codigo: 'LAB-101', nombre: 'Laboratorio de Electrónica', ubicacion: 'Pabellón A · Piso 1', capacidad: 24, icono: '⚡' },
  { id: 2, codigo: 'LAB-202', nombre: 'Laboratorio de Automatización', ubicacion: 'Pabellón B · Piso 2', capacidad: 20, icono: '⚙' },
  { id: 3, codigo: 'LAB-303', nombre: 'Laboratorio de Comunicaciones', ubicacion: 'Pabellón C · Piso 3', capacidad: 18, icono: '⌁' },
  { id: 4, codigo: 'LAB-104', nombre: 'Laboratorio de Computación', ubicacion: 'Pabellón A · Piso 1', capacidad: 30, icono: '▣' }
];

const STORAGE_KEY = 'reservalab-semana12-demo-v1';
const HORARIO_INICIO = 7;
const HORARIO_FIN = 22;
const el = (id) => document.getElementById(id);

const form = el('booking-form');
const selectLab = el('lab-select');
const dateInput = el('booking-date');
const startSelect = el('start-time');
const durationSelect = el('duration');
const slotGrid = el('slot-grid');
const feedback = el('form-feedback');

function localISODate(daysAhead = 0) {
  const fecha = new Date();
  fecha.setHours(12, 0, 0, 0); // evita cambios de fecha por UTC
  fecha.setDate(fecha.getDate() + daysAhead);
  const year = fecha.getFullYear();
  const month = String(fecha.getMonth() + 1).padStart(2, '0');
  const day = String(fecha.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

function formatearFecha(iso) {
  const [y, m, d] = iso.split('-').map(Number);
  return new Intl.DateTimeFormat('es-PE', { day: 'numeric', month: 'short', year: 'numeric' })
    .format(new Date(y, m - 1, d, 12));
}

function hora(h) { return `${String(h).padStart(2, '0')}:00`; }
function actualLab() { return LABORATORIOS.find((lab) => String(lab.id) === selectLab.value) || LABORATORIOS[0]; }
function inicio() { return Number(startSelect.value); }
function duracion() { return Number(durationSelect.value); }
function fin() { return inicio() + duracion(); }

// Datos ficticios deterministas relativos al día actual. Solo estado Aprobada
// bloquea el horario, de acuerdo con los casos de uso del proyecto grupal.
function bloquesAprobados() {
  return [
    { laboratorioId: 1, fecha: localISODate(0), inicio: 10, fin: 12 },
    { laboratorioId: 1, fecha: localISODate(1), inicio: 15, fin: 17 },
    { laboratorioId: 2, fecha: localISODate(0), inicio: 9, fin: 11 },
    { laboratorioId: 2, fecha: localISODate(1), inicio: 12, fin: 14 },
    { laboratorioId: 3, fecha: localISODate(0), inicio: 14, fin: 16 },
    { laboratorioId: 4, fecha: localISODate(1), inicio: 8, fin: 10 }
  ];
}

function intervalosSeSuperponen(aInicio, aFin, bInicio, bFin) {
  return aInicio < bFin && bInicio < aFin;
}

function hayConflicto(laboratorioId, fecha, horaInicio, horaFin) {
  return bloquesAprobados().some((r) =>
    r.laboratorioId === laboratorioId && r.fecha === fecha &&
    intervalosSeSuperponen(horaInicio, horaFin, r.inicio, r.fin));
}

function cargarSolicitudes() {
  try {
    const raw = JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]');
    if (!Array.isArray(raw)) return [];
    return raw.filter((r) =>
      r && Number.isInteger(r.id) && Number.isInteger(r.laboratorioId) &&
      /^\d{4}-\d{2}-\d{2}$/.test(r.fecha) &&
      Number.isInteger(r.inicio) && Number.isInteger(r.fin) &&
      r.inicio >= HORARIO_INICIO && r.fin <= HORARIO_FIN &&
      r.fin > r.inicio && r.estado === 'Pendiente' &&
      LABORATORIOS.some((lab) => lab.id === r.laboratorioId)
    ).slice(0, 40);
  } catch {
    return [];
  }
}

let solicitudes = cargarSolicitudes();
function guardarSolicitudes() {
  try { localStorage.setItem(STORAGE_KEY, JSON.stringify(solicitudes)); }
  catch { mostrarFeedback('El navegador no permitió guardar los datos. La solicitud solo quedará en esta sesión.', 'error'); }
}

function mostrarFeedback(mensaje, tipo) {
  feedback.textContent = mensaje;
  feedback.className = `form-feedback ${tipo}`;
  feedback.hidden = false;
}

function ocultarFeedback() { feedback.hidden = true; feedback.textContent = ''; }

function llenarLaboratorios() {
  selectLab.replaceChildren();
  for (const lab of LABORATORIOS) {
    const option = new Option(`${lab.codigo} · ${lab.nombre}`, String(lab.id));
    selectLab.add(option);
  }
  el('lab-count').textContent = String(LABORATORIOS.length);
}

function llenarHoras() {
  for (let h = HORARIO_INICIO; h < HORARIO_FIN; h += 1) startSelect.add(new Option(hora(h), String(h)));
  startSelect.value = '9';
}

function mostrarLaboratorio() {
  const lab = actualLab();
  const icon = document.createElement('span'); icon.className = 'lab-emoji'; icon.setAttribute('aria-hidden', 'true'); icon.textContent = lab.icono;
  const info = document.createElement('div');
  const title = document.createElement('strong'); title.textContent = `${lab.codigo} · ${lab.nombre}`;
  const detail = document.createElement('small'); detail.textContent = `${lab.ubicacion} · Capacidad para ${lab.capacidad} personas`;
  info.append(title, detail);
  el('selected-lab').replaceChildren(icon, info);
}

function crearSlot(h) {
  const ocupado = hayConflicto(actualLab().id, dateInput.value, h, h + 1);
  const seleccionado = h >= inicio() && h < fin();
  const button = document.createElement('button');
  button.type = 'button';
  button.className = `slot${seleccionado && !ocupado ? ' selected' : ''}`;
  button.disabled = ocupado;
  button.setAttribute('aria-label', `${hora(h)} a ${hora(h + 1)}: ${ocupado ? 'ocupado' : seleccionado ? 'seleccionado' : 'disponible'}`);
  button.setAttribute('aria-pressed', String(seleccionado && !ocupado));
  const small = document.createElement('span');
  button.textContent = hora(h);
  small.textContent = ocupado ? 'Ocupado' : seleccionado ? 'Seleccionado' : 'Disponible';
  button.append(small);
  if (!ocupado) button.addEventListener('click', () => { startSelect.value = String(h); actualizarVista(); });
  return button;
}

function actualizarResumen() {
  const laboratorio = actualLab();
  const valido = fin() <= HORARIO_FIN;
  const choque = valido && hayConflicto(laboratorio.id, dateInput.value, inicio(), fin());
  const line1 = document.createElement('strong');
  line1.textContent = valido ? `${formatearFecha(dateInput.value)} · ${hora(inicio())} a ${hora(fin())}` : 'Horario fuera del rango permitido';
  const line2 = document.createElement('span');
  line2.textContent = !valido ? 'El horario académico termina a las 22:00.' : choque
    ? 'Hay una reserva aprobada que se superpone con tu franja.'
    : `${laboratorio.codigo} · ${laboratorio.nombre} · Franja libre en los datos de muestra.`;
  el('booking-summary').replaceChildren(line1, line2);
}

function actualizarVista() {
  mostrarLaboratorio();
  const slots = Array.from({ length: HORARIO_FIN - HORARIO_INICIO }, (_, i) => crearSlot(i + HORARIO_INICIO));
  slotGrid.replaceChildren(...slots);
  actualizarResumen();
}

function mostrarSolicitudes() {
  el('request-count').textContent = String(solicitudes.length);
  const contenedor = el('requests-list');
  if (!solicitudes.length) {
    const empty = document.createElement('div'); empty.className = 'empty-state';
    const symbol = document.createElement('span'); symbol.className = 'empty-icon'; symbol.setAttribute('aria-hidden', 'true'); symbol.textContent = '▤';
    const info = document.createElement('div');
    const title = document.createElement('strong'); title.textContent = 'Todavía no has solicitado un laboratorio.';
    const text = document.createElement('span'); text.textContent = 'Completa el formulario para crear tu primera solicitud de ejemplo.';
    info.append(title, text); empty.append(symbol, info);
    contenedor.replaceChildren(empty);
    return;
  }
  const fragment = document.createDocumentFragment();
  for (const solicitud of [...solicitudes].reverse()) {
    const lab = LABORATORIOS.find((l) => l.id === solicitud.laboratorioId);
    const item = document.createElement('article'); item.className = 'request-item';
    const details = document.createElement('div');
    const name = document.createElement('strong'); name.textContent = `${lab.codigo} · ${lab.nombre}`;
    const time = document.createElement('small'); time.textContent = `${formatearFecha(solicitud.fecha)} · ${hora(solicitud.inicio)} a ${hora(solicitud.fin)}`;
    details.append(name, time);
    const actions = document.createElement('div'); actions.className = 'request-actions';
    const status = document.createElement('span'); status.className = 'status-tag'; status.textContent = 'Pendiente';
    const cancel = document.createElement('button'); cancel.type = 'button'; cancel.className = 'cancel-btn'; cancel.textContent = 'Eliminar demo';
    cancel.setAttribute('aria-label', `Eliminar solicitud de ejemplo del ${formatearFecha(solicitud.fecha)} a las ${hora(solicitud.inicio)}`);
    cancel.addEventListener('click', () => { solicitudes = solicitudes.filter((s) => s.id !== solicitud.id); guardarSolicitudes(); mostrarSolicitudes(); mostrarFeedback('La solicitud de demostración fue eliminada.', 'success'); });
    actions.append(status, cancel); item.append(details, actions); fragment.append(item);
  }
  contenedor.replaceChildren(fragment);
}

function fechaEsValida(iso) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(iso)) return false;
  const [y,m,d] = iso.split('-').map(Number);
  const dt = new Date(y,m-1,d,12);
  return dt.getFullYear() === y && dt.getMonth() === m-1 && dt.getDate() === d && iso >= localISODate(0);
}

form.addEventListener('submit', (event) => {
  event.preventDefault();
  ocultarFeedback();
  const laboratorioId = actualLab().id;
  const fecha = dateInput.value;
  const horaInicio = inicio();
  const horaFin = fin();
  if (!fechaEsValida(fecha)) { mostrarFeedback('Elige una fecha válida que no haya pasado.', 'error'); dateInput.focus(); return; }
  if (!Number.isInteger(horaInicio) || ![1,2].includes(duracion()) || horaInicio < HORARIO_INICIO || horaFin > HORARIO_FIN) {
    mostrarFeedback('Selecciona una franja válida dentro del horario académico (07:00–22:00).', 'error'); startSelect.focus(); return;
  }
  if (hayConflicto(laboratorioId, fecha, horaInicio, horaFin)) {
    mostrarFeedback('Este horario se superpone con una reserva aprobada. Elige otra franja.', 'error'); return;
  }
  if (solicitudes.some((s) => s.laboratorioId === laboratorioId && s.fecha === fecha && s.inicio === horaInicio && s.fin === horaFin)) {
    mostrarFeedback('Ya tienes una solicitud pendiente idéntica en esta demostración.', 'error'); return;
  }
  if (solicitudes.length >= 40) { mostrarFeedback('La demostración admite hasta 40 solicitudes guardadas.', 'error'); return; }
  solicitudes.push({ id: Date.now() + Math.floor(Math.random() * 1000), laboratorioId, fecha, inicio: horaInicio, fin: horaFin, estado: 'Pendiente' });
  guardarSolicitudes(); mostrarSolicitudes(); actualizarVista();
  mostrarFeedback('Solicitud de ejemplo registrada con estado Pendiente. No se ha enviado a ningún servidor.', 'success');
  el('solicitudes').scrollIntoView({ behavior: 'smooth', block: 'start' });
});

selectLab.addEventListener('change', actualizarVista);
dateInput.addEventListener('change', () => { ocultarFeedback(); actualizarVista(); });
startSelect.addEventListener('change', actualizarVista);
durationSelect.addEventListener('change', actualizarVista);

llenarLaboratorios();
llenarHoras();
dateInput.min = localISODate();
dateInput.value = localISODate();
mostrarSolicitudes();
actualizarVista();
