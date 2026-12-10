import { userFormView } from './users.js';
import { adminWorkshops } from './admin-workshops.js';
import { enrollmentView } from './enrollments.js';
import { catalogView } from './workshops.js';
import { clearSession, loadSession, request, saveSession } from './api.js';
import { button, showAlert, whileBusy } from './ui.js';

const login = document.querySelector('#login');
const loginForm = document.querySelector('#login-form');
const loginAlert = document.querySelector('#login-alert');
const workspace = document.querySelector('#workspace');
const workspaceAlert = document.querySelector('#workspace-alert');
const navigation = document.querySelector('#navigation');
const catalog = document.querySelector('#catalog');
const enrollments = document.querySelector('#enrollments');
const users = document.querySelector('#users');

let session = loadSession();

function showLogin(message) {
  session = null;
  clearSession();
  workspace.classList.add('hidden');
  login.classList.remove('hidden');
  loginForm.reset();
  document.querySelector('#user-form').reset();
  document.querySelectorAll('dialog[open]').forEach(dialog => dialog.close());
  showAlert(loginAlert, message);
  loginForm.elements.email.focus();
}

function showWorkspace() {
  login.classList.add('hidden');
  workspace.classList.remove('hidden');
  showAlert(workspaceAlert);
  document.querySelector('#current-user').textContent = session.name + ' · ' + session.role;
  const activeSession = session;
  const fetchApi = (path, options) => request(path, { ...options, token: activeSession.token });
  const current = () => session === activeSession;
  async function run(action, list, alert = workspaceAlert) {
    if (!current()) return;
    try {
      showAlert(alert);
      await action(current);
    } catch (error) {
      if (!current()) return;
      if (error.status === 401) {
        showLogin(error.message);
      } else {
        list?.replaceChildren();
        showAlert(alert, error.message);
      }
    }
  }

  const userView = session.role === 'USER' ? enrollmentView({ fetchApi, run, workspaceAlert }) : null;
  const adminView = session.role === 'ADMIN' ? adminWorkshops({ fetchApi, run, workspaceAlert }) : null;
  const refreshCatalog = catalogView({
    fetchApi,
    run,
    renderActions: userView?.addActions ?? adminView?.addActions,
    getEnrollments: userView?.getEnrollments
  });
  const newWorkshop = document.querySelector('#new-workshop');
  newWorkshop.classList.toggle('hidden', !adminView);
  newWorkshop.onclick = adminView ? () => adminView.edit(null, refreshCatalog) : null;
  const sections = [{ title: 'Talleres', panel: catalog, open: refreshCatalog }];
  if (adminView) {
    const openUsers = userFormView({ fetchApi, run, workspaceAlert });
    sections.push({ title: 'Usuarios', panel: users, open: openUsers });
  }
  if (userView) sections.push({ title: 'Mis inscripciones', panel: enrollments, open: userView.refresh });

  function select(section) {
    showAlert(workspaceAlert);
    for (const item of sections) {
      const selected = item === section;
      item.panel.classList.toggle('hidden', !selected);
      item.tab.classList.toggle('active', selected);
      if (selected) item.tab.setAttribute('aria-current', 'page');
      else item.tab.removeAttribute('aria-current');
    }
    section.open();
  }

  enrollments.classList.add('hidden');
  users.classList.add('hidden');
  for (const section of sections) {
    section.tab = button(section.title, '', () => select(section));
    section.tab.className = 'tab';
  }
  navigation.replaceChildren(...sections.map(section => section.tab));
  select(sections[0]);
}

loginForm.addEventListener('submit', async event => {
  event.preventDefault();
  const body = Object.fromEntries(new FormData(loginForm));
  showAlert(loginAlert);
  await whileBusy(event.submitter, async () => {
    try {
      session = await request('/auth/login', { method: 'POST', body });
      saveSession(session);
      loginForm.reset();
      showWorkspace();
    } catch (error) {
      showAlert(loginAlert, error.message);
    }
  });
});

document.querySelector('#logout').addEventListener('click', () => showLogin());
loginForm.querySelector('button[type="submit"]').disabled = false;
if (session) showWorkspace();
