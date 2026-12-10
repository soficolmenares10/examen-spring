import { element } from './ui.js';

const states = {
  PROGRAMADO: 'Programado',
  EN_CURSO: 'En curso',
  FINALIZADO: 'Finalizado',
  CANCELADO: 'Cancelado'
};

export function fillStates(select, allLabel) {
  select.replaceChildren();
  if (allLabel) select.add(new Option(allLabel, ''));
  for (const [value, label] of Object.entries(states)) select.add(new Option(label, value));
}

export function formatDate(value) {
  return new Intl.DateTimeFormat('es-CO', {
    dateStyle: 'medium',
    timeStyle: 'short'
  }).format(new Date(value));
}

export function workshopCard(workshop) {
  const card = element('article', undefined, 'card');
  const state = element('span', states[workshop.status], 'badge badge-' + workshop.status.toLowerCase());
  card.append(
    element('h2', workshop.title, 'card-title'),
    element('p', workshop.category + ' · ' + formatDate(workshop.startDate), 'card-meta'),
    element('p', 'Mentor: ' + (workshop.mentorName ?? 'Sin asignar'), 'card-meta'),
    element('p', workshop.description ?? ''),
    state,
    element('p', 'Cupos disponibles: ' + workshop.availableSpots + ' de ' + workshop.maxCapacity)
  );
  return card;
}

export function catalogView({ fetchApi, run, renderActions, getEnrollments }) {
  const form = document.querySelector('#catalog-filters');
  const list = document.querySelector('#workshop-list');
  fillStates(form.elements.status, 'Todos los estados');
  form.elements.category.value = '';
  let latestLoad = 0;

  function refresh() {
    const load = ++latestLoad;
    const filters = new URLSearchParams();
    for (const [name, value] of new FormData(form)) {
      if (value.trim()) filters.set(name, value.trim());
    }

    list.replaceChildren(element('p', 'Cargando talleres…', 'text-muted'));
    return run(async current => {
      const query = filters.size ? '?' + filters.toString() : '';
      const [workshops, enrollments] = await Promise.all([
        fetchApi('/workshops' + query),
        getEnrollments?.() ?? []
      ]);
      const enrolledIds = new Set(enrollments.map(enrollment => enrollment.workshopId));
      if (!current() || load !== latestLoad) return;
      const cards = workshops.map(workshop => {
        const card = workshopCard(workshop);
        renderActions?.(card, workshop, refresh, enrolledIds);
        return card;
      });
      if (!cards.length) cards.push(element('p', 'No hay talleres con estos filtros.'));
      list.replaceChildren(...cards);
    }, list);
  }

  form.onsubmit = event => {
    event.preventDefault();
    refresh();
  };
  form.onreset = () => setTimeout(refresh, 0);

  return refresh;
}
