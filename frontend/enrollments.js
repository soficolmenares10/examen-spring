import { button, element, showAlert } from './ui.js';
import { formatDate } from './workshops.js';

export function enrollmentView({ fetchApi, run, workspaceAlert }) {
  const list = document.querySelector('#enrollment-list');
  const getEnrollments = () => fetchApi('/enrollments/my');

  async function change(workshopId, method, action, reload) {
    action.disabled = true;
    await run(async current => {
      await fetchApi('/workshops/' + workshopId + '/enroll', { method });
      if (!current()) return;
      await reload();
      if (current() && !workspaceAlert.textContent) {
        const message = method === 'POST' ? 'Inscripción confirmada.' : 'Inscripción cancelada.';
        showAlert(workspaceAlert, message, 'success');
      }
    });
    if (action.isConnected) action.disabled = false;
  }

  function addActions(card, workshop, reload, enrolledIds) {
    const enrolled = enrolledIds.has(workshop.id);
    const action = button(enrolled ? 'Ya estás inscrito' : 'Inscribirme', 'btn-primary', () => {
      change(workshop.id, 'POST', action, reload);
    });
    action.disabled = enrolled || workshop.status !== 'PROGRAMADO' || workshop.availableSpots < 1;
    const actions = element('div', undefined, 'card-actions');
    actions.append(action);
    card.append(actions);
  }

  function refresh() {
    list.replaceChildren(element('p', 'Cargando inscripciones…', 'text-muted'));
    return run(async current => {
      const [enrollments, workshops] = await Promise.all([getEnrollments(), fetchApi('/workshops')]);
      if (!current()) return;
      const workshopsById = new Map(workshops.map(workshop => [workshop.id, workshop]));
      const cards = enrollments.map(enrollment => {
        const card = element('article', undefined, 'card');
        const action = button('Cancelar inscripción', 'btn-danger', () => {
          change(enrollment.workshopId, 'DELETE', action, refresh);
        });
        action.disabled = workshopsById.get(enrollment.workshopId)?.status !== 'PROGRAMADO';
        card.append(
          element('h2', enrollment.workshopTitle, 'card-title'),
          element('p', 'Inscrito el ' + formatDate(enrollment.enrolledAt), 'card-meta'),
          action
        );
        return card;
      });
      if (!cards.length) cards.push(element('p', 'Todavía no tienes inscripciones.'));
      list.replaceChildren(...cards);
    }, list);
  }

  return { addActions, refresh, getEnrollments };
}
