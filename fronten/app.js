const API = 'http://localhost:8080';
const $ = (id) => document.getElementById(id);
const tokenKey = 'incidencias.jwt';
let token = localStorage.getItem(tokenKey);
let currentUser = null;
let roles = [];

function showMessage(message, ok = false) {
  const box = $('notice'); box.textContent = message; box.className = ok ? 'ok' : '';
}
function jwtPayload(value) {
  try { return JSON.parse(atob(value.split('.')[1].replace(/-/g, '+').replace(/_/g, '/'))); }
  catch { return null; }
}
async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await fetch(API + path, { ...options, headers });
  const raw = await response.text();
  let body; try { body = raw ? JSON.parse(raw) : null; } catch { body = raw; }
  if (!response.ok) {
    if (response.status === 401) logout(false);
    const detail = body?.error || body?.message || (typeof body === 'string' ? body : response.statusText);
    throw new Error(`${response.status}: ${detail || 'Error en la petición'}`);
  }
  return body;
}
function logout(notify = true) {
  token = null; currentUser = null; roles = []; localStorage.removeItem(tokenKey);
  $('auth').classList.remove('hidden'); $('workspace').classList.add('hidden'); $('logout').classList.add('hidden');
  if (notify) showMessage('Sesión cerrada.', true);
}
function isRole(name) { return roles.includes('ROLE_' + name); }
function formObject(form) { return Object.fromEntries(new FormData(form).entries()); }
async function loadIncidents() {
  try {
    const canSeeAll = isRole('TECNICO') || isRole('ADMIN');
    const records = await api(canSeeAll ? '/incidencias/all' : '/incidencias');
    $('listTitle').textContent = canSeeAll ? 'Todas las incidencias' : 'Mis incidencias';
    $('count').textContent = records.length;
    const list = $('incidents'); list.replaceChildren();
    if (!records.length) { list.innerHTML = '<p class="muted">Todavía no hay incidencias.</p>'; return; }
    records.forEach((incident) => list.append(makeIncident(incident)));
  } catch (error) { showMessage(error.message); }
}
function makeIncident(item) {
  const article = document.createElement('article'); article.className = 'item';
  const author = item.usuario?.nombre || item.usuario?.email || `Usuario ${item.usuario?.id ?? ''}`;
  const title = document.createElement('h4'); const description = document.createElement('p');
  const meta = document.createElement('div'); meta.className = 'meta';
  const actionsContainer = document.createElement('div'); actionsContainer.className = 'item-actions';
  article.append(title, description, meta, actionsContainer);
  title.textContent = item.titulo || 'Incidencia';
  description.textContent = item.descripcion || '';
  meta.textContent = `${item.estado || 'ABIERTA'} · ${item.fecha_de_creacion || ''} · ${author}`;
  const actions = actionsContainer;
  if (isRole('TECNICO') || isRole('ADMIN')) {
    const select = document.createElement('select');
    ['ABIERTA', 'EN_PROCESO', 'RESUELTA'].forEach(v => select.add(new Option(v, v)));
    select.value = item.estado || 'ABIERTA';
    const update = document.createElement('button'); update.className = 'secondary'; update.textContent = 'Cambiar estado';
    update.onclick = async () => { try { await api(`/incidencias/${item.id}`, { method: 'PUT', body: JSON.stringify({ estado: select.value }) }); showMessage('Estado actualizado.', true); loadIncidents(); } catch (e) { showMessage(e.message); } };
    actions.append(select, update);
  }
  if (isRole('ADMIN')) {
    const del = document.createElement('button'); del.className = 'danger'; del.textContent = 'Eliminar';
    del.onclick = async () => { try { await api(`/incidencias/${item.id}`, { method: 'DELETE' }); showMessage('Incidencia eliminada.', true); loadIncidents(); } catch (e) { showMessage(e.message); } };
    actions.append(del);
  }
  return article;
}
async function loadUsers() {
  try {
    const users = await api('/auth/user'); const list = $('users'); list.replaceChildren();
    users.forEach(user => {
      const row = document.createElement('div'); row.className = 'item';
      const title = document.createElement('strong'); title.textContent = `${user.nombre} · ${user.email}`;
      const select = document.createElement('select');
      ['ROLE_USER', 'ROLE_TECNICO', 'ROLE_ADMIN'].forEach(role => select.add(new Option(role, role)));
      select.value = user.roles;
      const save = document.createElement('button'); save.className = 'secondary'; save.textContent = 'Guardar rol';
      save.onclick = async () => { try { await api(`/auth/user-role/${user.id}`, { method: 'PUT', body: JSON.stringify({ rol: select.value }) }); showMessage('Rol actualizado. El cambio se reflejará al iniciar sesión de nuevo.', true); } catch (e) { showMessage(e.message); } };
      const actions = document.createElement('div'); actions.className = 'item-actions'; actions.append(select, save); row.append(title, actions); list.append(row);
    });
  } catch (error) { showMessage(error.message); }
}
async function startSession(value) {
  token = value; localStorage.setItem(tokenKey, token);
  const payload = jwtPayload(token);
  if (!payload || payload.exp * 1000 <= Date.now()) { logout(false); throw new Error('El token es inválido o ha caducado.'); }
  roles = payload.roles || [];
  currentUser = { nombre: `usuario ${payload.sub}` };
  $('auth').classList.add('hidden'); $('workspace').classList.remove('hidden'); $('logout').classList.remove('hidden');
  $('welcome').textContent = `Hola, ${currentUser.nombre || currentUser.email || 'usuario'}`;
  $('roleText').textContent = roles.join(' · ');
  $('adminPanel').classList.toggle('hidden', !isRole('ADMIN'));
  await loadIncidents(); if (isRole('ADMIN')) await loadUsers();
}
$('loginForm').addEventListener('submit', async event => {
  event.preventDefault(); try { const result = await api('/auth/login', { method: 'POST', body: JSON.stringify(formObject(event.currentTarget)) }); await startSession(result.token); showMessage('Sesión iniciada.', true); } catch (e) { showMessage(e.message); }
});
$('registerForm').addEventListener('submit', async event => {
  event.preventDefault(); try { await api('/auth/register', { method: 'POST', body: JSON.stringify(formObject(event.currentTarget)) }); showMessage('Cuenta creada. Ya puedes iniciar sesión.', true); event.currentTarget.reset(); } catch (e) { showMessage(e.message); }
});
$('incidentForm').addEventListener('submit', async event => {
  event.preventDefault(); try { await api('/incidencias', { method: 'POST', body: JSON.stringify(formObject(event.currentTarget)) }); showMessage('Incidencia creada.', true); event.currentTarget.reset(); await loadIncidents(); } catch (e) { showMessage(e.message); }
});
$('logout').onclick = () => logout(); $('reload').onclick = loadIncidents;
if (token) { const payload = jwtPayload(token); if (payload?.exp * 1000 > Date.now()) startSession(token).catch(e => showMessage(e.message)); else logout(false); }
