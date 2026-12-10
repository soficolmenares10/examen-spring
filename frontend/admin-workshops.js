import { button, element, showAlert, whileBusy } from './ui.js';
import { fillStates, formatDate } from './workshops.js';

export function adminWorkshops({ fetchApi, run, workspaceAlert }) {
  const dialog = document.querySelector('#workshop-dialog');
  const title = document.querySelector('#workshop-dialog-title');
  const form = document.querySelector('#workshop-form');
  const statusForm = document.querySelector('#status-form');
  const attendees = document.querySelector('#workshop-attendees');
  let attendeesRequest = 0;
  const alert = dialog.querySelector('[role="status"]');

  dialog.querySelector('.close-dialog').onclick = () => dialog.close();
  fillStates(statusForm.elements.status);

  function open(label, content) {
    title.textContent = label;
    for (const part of [form, statusForm, attendees]) part.classList.toggle('hidden', part !== content);
    showAlert(alert);
    dialog.showModal();
  }

  function submit(formToSave, send, reload, message) {
    formToSave.onsubmit = event => {
      event.preventDefault();
      whileBusy(event.submitter, () => run(async current => {
        await send();
        if (!current()) return;
        dialog.close();
        await reload();
        if (current() && !workspaceAlert.textContent) showAlert(workspaceAlert, message, 'success');
      }, null, alert));
    };
  }

  function edit(workshop, reload) {
    form.reset();
    if (workshop) {
      for (const key of ['title', 'mentorName', 'description', 'category', 'startDate', 'maxCapacity']) {
        form.elements[key].value = workshop[key] ?? '';
      }
    }
    open(workshop ? 'Editar taller' : 'Crear taller', form);
    submit(form, () => {
      const body = Object.fromEntries(new FormData(form));
      body.title = body.title.trim();
      body.mentorName = body.mentorName.trim();
      body.category = body.category.trim();
      body.maxCapacity = Number(body.maxCapacity);
      return fetchApi(workshop ? '/workshops/' + workshop.id : '/workshops', {
        method: workshop ? 'PUT' : 'POST', body
      });
    }, reload, workshop ? 'Taller actualizado.' : 'Taller creado.');
  }

  function changeStatus(workshop, reload) {
    statusForm.elements.status.value = workshop.status;
    open('Cambiar estado', statusForm);
    submit(statusForm, () => fetchApi('/workshops/' + workshop.id + '/status', {
      method: 'PATCH',
      body: { status: statusForm.elements.status.value }
    }), reload, 'Estado actualizado.');
  }

  function showAttendees(workshop) {
    const load = ++attendeesRequest;
    attendees.replaceChildren(element('p', 'Cargando inscritos…'));
    open('Inscritos · ' + workshop.title, attendees);
    run(async current => {
      const entries = await fetchApi('/workshops/' + workshop.id + '/enrollments');
      if (!current() || !dialog.open || load !== attendeesRequest || attendees.classList.contains('hidden')) return;
      if (!entries.length) {
        attendees.replaceChildren(element('p', 'Este taller aún no tiene inscritos.'));
        return;
      }

      const table = element('table');
      const headings = table.createTHead().insertRow();
      for (const label of ['Nombre', 'Correo', 'Fecha de inscripción']) {
        const cell = element('th', label);
        cell.scope = 'col';
        headings.append(cell);
      }
      const body = table.createTBody();
      for (const entry of entries) {
        const row = body.insertRow();
        for (const value of [entry.userName, entry.userEmail, formatDate(entry.enrolledAt)]) {
          row.insertCell().textContent = value;
        }
      }
      const wrapper = element('div', undefined, 'table-wrapper');
      wrapper.append(table);
      attendees.replaceChildren(wrapper);
    }, attendees, alert);
  }

  function addActions(card, workshop, reload) {
    const actions = element('div', undefined, 'card-actions');
    actions.append(
      button('Editar', 'btn-secondary', () => edit(workshop, reload)),
      button('Cambiar estado', 'btn-secondary', () => changeStatus(workshop, reload)),
      button('Ver inscritos', 'btn-secondary', () => showAttendees(workshop))
    );
    card.append(actions);
  }

  return { edit, addActions };
}
