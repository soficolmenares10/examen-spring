const API_URL = 'http://localhost:8080/api';
const SESSION_KEY = 'campustech.session';

export function loadSession() {
  try {
    const session = JSON.parse(localStorage.getItem(SESSION_KEY));

    if (session?.token && ['USER', 'ADMIN'].includes(session.role)) {
      return session;
    }
  } catch {
    // Una sesión guardada con un formato inválido se descarta.
  }

  return null;
}

export function saveSession(session) {
  localStorage.setItem(SESSION_KEY, JSON.stringify(session));
}

export function clearSession() {
  localStorage.removeItem(SESSION_KEY);
}

export async function request(path, { method = 'GET', body, token } = {}) {
  const headers = { Accept: 'application/json' };

  if (token) {
    headers.Authorization = 'Bearer ' + token;
  }

  if (body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }

  let response;

  try {
    response = await fetch(API_URL + path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body)
    });
  } catch {
    throw new Error('No se pudo conectar con el servidor de CampusTech Hub.');
  }

  const data = response.status === 204
    ? undefined
    : await response.json().catch(() => undefined);

  if (!response.ok) {
    const error = new Error(
      data?.message || 'La solicitud falló (' + response.status + ').'
    );

    error.status = response.status;
    throw error;
  }

  return data;
}