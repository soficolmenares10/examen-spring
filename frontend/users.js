import { showAlert, whileBusy } from './ui.js';

export function userFormView({ fetchApi, run, workspaceAlert }) {
  const form = document.querySelector('#user-form');

  form.onsubmit = event => {
    event.preventDefault();
    const body = Object.fromEntries(new FormData(form));
    body.name = body.name.trim();
    whileBusy(event.submitter, () => run(async current => {
      await fetchApi('/users', { method: 'POST', body });
      if (!current()) return;
      form.reset();
      showAlert(workspaceAlert, 'Usuario creado correctamente.', 'success');
    }));
  };

  return () => form.reset();
}
