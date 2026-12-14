import { apiErrorMessage } from './api/errors';
import { IncidenciasDePreventivosApi, parseDate, PreventivosApi, serializeDate, UsuariosApi } from './api/generated';
import { collectPages, lookupPage } from './api/pagination';
import { personName } from './format';
import { createIncidentReporter } from './incident-dialogs';

const inspectorActions = {
  PENDING: 'Asignar inspector',
  ASSIGNED: 'Reasignar inspector',
  IN_PROGRESS: 'Reasignar inspector',
};

function preventiveAction(label, preventive, handler) {
  const button = document.createElement('button');
  button.type = 'button';
  button.className = 'btn btn-sm btn-outline-secondary';
  button.textContent = label;
  button.setAttribute('aria-label', `${label}: ${preventive.preventiveCode}`);
  button.addEventListener('click', handler);
  return button;
}

async function loadStatusLabels(api, labels) {
  if (labels.size > 0) {
    return;
  }

  try {
    const { data: statuses } = await api.getAllStatuses();
    for (const { code, description } of statuses) {
      labels.set(code, description);
    }
  } catch {
    // Los listados muestran el código si el catálogo no está disponible.
  }
}

function renderPreventiveCells(row, preventive, statusLabels) {
  const { machine } = preventive.preventivePlanAssignment;
  row.insertCell().textContent = preventive.preventiveCode;
  row.insertCell().textContent = `${machine.name} (${machine.assetCode})`;
  row.insertCell().textContent = preventive.planName;
  row.insertCell().textContent = serializeDate(preventive.dueDate);
  row.insertCell().textContent = statusLabels.get(preventive.status) ?? preventive.status;
}

function createPreventiveIncidentLinks(configuration, onOpen, message) {
  const api = new IncidenciasDePreventivosApi(configuration);
  const buttons = new Map();
  let request;

  function show(id) {
    const button = buttons.get(id);
    if (button) {
      button.hidden = false;
    }
  }

  function cancel() {
    request?.abort();
    request = undefined;
  }

  return {
    button(preventive) {
      const { id } = preventive;
      const button = preventiveAction('Ver incidencias', preventive, () => onOpen(preventive));
      button.hidden = buttons.get(id)?.hidden ?? true;
      buttons.set(id, button);
      return button;
    },
    show,
    cancel,
    reset() {
      cancel();
      buttons.clear();
    },
    async check() {
      const controller = new AbortController();
      request = controller;
      const { signal } = controller;
      const checks = await Promise.allSettled(Array.from(buttons.keys(), async (id) => {
        const { data } = await api.findAllIncidentsByPreventiveId({ preventiveId: id, page: 0, size: 1 }, { signal });
        if (!signal.aborted && data.content.length > 0) {
          show(id);
        }
      }));
      if (request === controller) {
        request = undefined;
        if (checks.some((check) => check.status === 'rejected')) {
          message.textContent += ' No se han podido comprobar las incidencias de algunos preventivos.';
        }
      }
    },
  };
}

export function createPreventiveList(configuration, onBusy, showIncidents) {
  const preventivesApi = new PreventivosApi(configuration);
  const usersApi = new UsuariosApi(configuration);
  const generate = document.querySelector('#generate-preventives');
  const notice = document.querySelector('#preventives-notice');
  const assignDialog = document.querySelector('#assign-inspector');
  const assignTitle = document.querySelector('#assign-inspector-title');
  const assignPreventive = document.querySelector('#assign-inspector-preventive');
  const currentInspector = document.querySelector('#assign-inspector-current');
  const inspectorSelect = document.querySelector('#assign-inspector-user');
  const assignForm = document.querySelector('#assign-inspector-form');
  const assignButton = assignForm.querySelector('button[type="submit"]');
  const cancelAssignment = document.querySelector('#cancel-assign-inspector');
  const assignMessage = document.querySelector('#assign-inspector-message');
  const filters = document.querySelector('#preventives-filters');
  const filterType = document.querySelector('#preventives-filter-type');
  const filterStatus = document.querySelector('#preventives-filter-status');
  const filterFields = filters.querySelectorAll('fieldset');
  const applyFilter = filters.querySelector('button[type="submit"]');
  const message = document.querySelector('#preventives-message');
  const incidentLinks = createPreventiveIncidentLinks(
    configuration, (preventive) => !generate.disabled && showIncidents(preventive), message,
  );
  const table = document.querySelector('#preventives-table');
  const rows = document.querySelector('#preventives-rows');
  const pagination = document.querySelector('#preventives-pagination');
  const previous = document.querySelector('#preventives-previous');
  const next = document.querySelector('#preventives-next');
  const statusLabels = new Map();
  let currentPage = 0;
  let totalPages = 0;
  let activeFilter = { type: 'all' };
  let selectedPreventive;
  let inspectorsRequest;

  function setControlsBusy(busy) {
    onBusy(busy);
    generate.disabled = busy;
    applyFilter.disabled = busy;
    assignButton.disabled = busy || inspectorSelect.options.length <= 1;
    cancelAssignment.disabled = busy;
    previous.disabled = busy || currentPage === 0;
    next.disabled = busy || currentPage + 1 >= totalPages;
  }

  const queries = {
    all: (_, page) => preventivesApi.findAllPreventives({ page }),
    status: ({ value }, page) => preventivesApi.findPreventivesByStatus({ status: value, page }),
    plan: ({ value }, page) => preventivesApi.findPreventivesByPreventivePlanId({ preventivePlanId: Number(value), page }),
    inspector: ({ value }, page) => preventivesApi.findPreventivesByAssignedInspectorId({ inspectorId: Number(value), page }),
    dates: ({ from, to }, page) => preventivesApi.findPreventivesByDueDate({ from: parseDate(from), to: parseDate(to), page }),
    'assigned-by-me': (_, page) => preventivesApi.findPreventivesAssignedByAuthenticatedAdministrator({ page }),
    code: ({ value }) => lookupPage(preventivesApi.findPreventiveByCode({ preventiveCode: value })),
    id: ({ value }) => lookupPage(preventivesApi.findPreventiveById({ id: Number(value) })),
  };

  async function loadFilterStatuses() {
    await loadStatusLabels(preventivesApi, statusLabels);
    if (filterStatus.options.length > 1) {
      return;
    }

    filterStatus.options[0].textContent = statusLabels.size > 0
      ? 'Selecciona un estado'
      : 'No se han podido cargar los estados';
    for (const [code, label] of statusLabels) {
      filterStatus.add(new Option(label, code));
    }
  }

  async function loadPreventives(page) {
    incidentLinks.cancel();
    setControlsBusy(true);
    message.textContent = 'Cargando preventivos…';

    try {
      const [{ data }] = await Promise.all([
        queries[activeFilter.type](activeFilter, page),
        loadFilterStatuses(),
      ]);
      currentPage = data.page;
      totalPages = data.totalPages;
      incidentLinks.reset();
      rows.replaceChildren();

      for (const preventive of data.content) {
        const inspector = preventive.assignedInspector;
        const row = rows.insertRow();
        renderPreventiveCells(row, preventive, statusLabels);
        row.insertCell().textContent = inspector ? personName(inspector) : 'Sin asignar';

        const actions = document.createElement('div');
        actions.className = 'form-actions';
        const actionLabel = inspectorActions[preventive.status];
        if (actionLabel) {
          actions.append(preventiveAction(actionLabel, preventive, () => openInspectorAssignment(preventive, actionLabel)));
        }
        actions.append(incidentLinks.button(preventive));
        row.insertCell().append(actions);
      }

      table.hidden = data.content.length === 0;
      pagination.hidden = totalPages <= 1;
      message.textContent = totalPages === 0
        ? 'No se encontraron preventivos.'
        : `Página ${currentPage + 1} de ${totalPages}.`;
      void incidentLinks.check();
    } catch (error) {
      message.textContent = await apiErrorMessage(error, 'No se ha podido cargar el listado de preventivos.');
    } finally {
      setControlsBusy(false);
    }
  }

  generate.addEventListener('click', async () => {
    setControlsBusy(true);
    notice.hidden = false;
    notice.textContent = 'Generando preventivos…';

    try {
      const { data: { generatedCount } } = await preventivesApi.generatePreventives();
      notice.textContent = generatedCount === 1
        ? 'Se generó 1 preventivo.'
        : `Se generaron ${generatedCount} preventivos.`;
      await loadPreventives(currentPage);
    } catch (error) {
      notice.textContent = await apiErrorMessage(error, 'No se han podido generar los preventivos.');
    } finally {
      setControlsBusy(false);
    }
  });

  filterType.addEventListener('change', () => {
    for (const field of filterFields) {
      const visible = field.dataset.preventiveFilters.split(' ').includes(filterType.value);
      field.hidden = !visible;
      field.disabled = !visible;
    }
  });

  filters.addEventListener('submit', (event) => {
    event.preventDefault();
    const fields = new FormData(filters);
    const type = fields.get('type');
    const value = fields.get('value')?.trim() ?? '';
    const from = fields.get('from');
    const to = fields.get('to');
    if (type === 'dates' && (!from || !to || parseDate(from) > parseDate(to))) {
      message.textContent = 'Indica un rango de fechas válido. La fecha inicial debe ser igual o anterior a la final.';
      return;
    }
    if (['status', 'plan', 'inspector', 'code', 'id'].includes(type) && value === '') {
      message.textContent = 'Introduce un valor para la búsqueda.';
      return;
    }

    activeFilter = { type, value, from, to };
    currentPage = 0;
    totalPages = 0;
    table.hidden = true;
    pagination.hidden = true;
    return loadPreventives(0);
  });

  async function openInspectorAssignment(preventive, actionLabel) {
    if (generate.disabled) {
      return;
    }

    inspectorsRequest?.abort();
    inspectorsRequest = new AbortController();
    const { signal } = inspectorsRequest;
    const inspector = preventive.assignedInspector;
    selectedPreventive = preventive;
    assignTitle.textContent = actionLabel;
    assignPreventive.textContent = `${preventive.preventiveCode} · ${preventive.planName}`;
    currentInspector.hidden = !inspector;
    currentInspector.textContent = inspector ? `Inspector actual: ${personName(inspector)}` : '';
    inspectorSelect.options.length = 1;
    assignButton.disabled = true;
    assignButton.textContent = inspector ? 'Guardar reasignación' : 'Guardar asignación';
    assignMessage.textContent = 'Cargando inspectores habilitados…';
    notice.hidden = true;
    assignDialog.showModal();

    try {
      const inspectors = await collectPages((page) => usersApi.findActiveUsersByRole(
        { role: 'ROLE_INSPECTOR', page, size: 100 },
        { signal },
      ));
      if (signal.aborted) {
        return;
      }

      for (const candidate of inspectors) {
        if (candidate.id !== inspector?.id) {
          inspectorSelect.add(new Option(`${personName(candidate)} (${candidate.email})`, String(candidate.id)));
        }
      }

      assignButton.disabled = inspectorSelect.options.length <= 1;
      assignMessage.textContent = assignButton.disabled ? 'No hay inspectores habilitados disponibles.' : '';
    } catch (error) {
      const errorMessage = await apiErrorMessage(error, 'No se han podido cargar los inspectores.');
      if (!signal.aborted) {
        assignMessage.textContent = errorMessage;
      }
    }
  }

  cancelAssignment.addEventListener('click', () => assignDialog.close());
  assignDialog.addEventListener('cancel', (event) => {
    if (cancelAssignment.disabled) {
      event.preventDefault();
    }
  });
  assignDialog.addEventListener('close', () => {
    if (!assignDialog.open) {
      inspectorsRequest?.abort();
      assignForm.reset();
    }
  });

  assignForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (assignButton.disabled) {
      return;
    }

    const fields = new FormData(assignForm);
    const wasAssigned = Boolean(selectedPreventive.assignedInspector);
    setControlsBusy(true);
    assignMessage.textContent = 'Guardando asignación…';

    try {
      const { data: preventive } = await preventivesApi.assignInspectorToPreventive({
        id: selectedPreventive.id,
        assignInspectorToPreventiveRequest: { inspectorId: Number(fields.get('inspectorId')) },
      });
      assignDialog.close();
      const inspector = personName(preventive.assignedInspector);
      notice.textContent = wasAssigned
        ? `Preventivo ${preventive.preventiveCode} reasignado a ${inspector}.`
        : `Preventivo ${preventive.preventiveCode} asignado a ${inspector}.`;
      notice.hidden = false;
      await loadPreventives(currentPage);
    } catch (error) {
      assignMessage.textContent = await apiErrorMessage(error, 'No se ha podido guardar la asignación del inspector.');
    } finally {
      setControlsBusy(false);
    }
  });

  previous.addEventListener('click', () => loadPreventives(currentPage - 1));
  next.addEventListener('click', () => loadPreventives(currentPage + 1));

  return {
    load() {
      if (!generate.disabled) {
        return loadPreventives(currentPage);
      }
    },
    reset() {
      incidentLinks.reset();
      currentPage = 0;
      totalPages = 0;
      activeFilter = { type: 'all' };
      filters.reset();
      filterType.dispatchEvent(new Event('change'));
      rows.replaceChildren();
      table.hidden = true;
      pagination.hidden = true;
      message.textContent = '';
      notice.hidden = true;
    },
  };
}

export function createMyPreventiveList(configuration, onBusy, showIncidents) {
  const preventivesApi = new PreventivosApi(configuration);
  const workDialog = document.querySelector('#preventive-work');
  const workTitle = document.querySelector('#preventive-work-title');
  const workReference = document.querySelector('#preventive-work-reference');
  const workForm = document.querySelector('#preventive-work-form');
  const workReport = document.querySelector('#preventive-work-report');
  const saveWork = workForm.querySelector('button[type="submit"]');
  const cancelWork = document.querySelector('#cancel-preventive-work');
  const workMessage = document.querySelector('#preventive-work-message');
  const notice = document.querySelector('#my-preventives-notice');
  const message = document.querySelector('#my-preventives-message');
  const incidentLinks = createPreventiveIncidentLinks(
    configuration, (preventive) => !busy && showIncidents(preventive), message,
  );
  const table = document.querySelector('#my-preventives-table');
  const rows = document.querySelector('#my-preventives-rows');
  const pagination = document.querySelector('#my-preventives-pagination');
  const previous = document.querySelector('#my-preventives-previous');
  const next = document.querySelector('#my-preventives-next');
  const statusLabels = new Map();
  const dateTimeFormat = new Intl.DateTimeFormat('es-ES', { dateStyle: 'short', timeStyle: 'short' });
  let currentPage = 0;
  let totalPages = 0;
  let busy = false;
  let editedWork;
  const incidentReporter = createIncidentReporter(configuration, {
    onBusy: setControlsBusy,
    onCreated(incident) {
      incidentLinks.show(incident.preventive.id);
      notice.hidden = false;
      notice.textContent = `Incidencia ${incident.incidentCode} comunicada.`;
    },
  });

  function setControlsBusy(value) {
    busy = value;
    previous.disabled = busy || currentPage === 0;
    next.disabled = busy || currentPage + 1 >= totalPages;
    saveWork.disabled = busy;
    cancelWork.disabled = busy;
    for (const button of rows.querySelectorAll('button')) {
      button.disabled = busy;
    }
    onBusy(busy);
  }

  function renderRow(row, preventive) {
    row.replaceChildren();
    renderPreventiveCells(row, preventive, statusLabels);
    row.insertCell().textContent = preventive.startedAt ? dateTimeFormat.format(preventive.startedAt) : '—';
    row.insertCell().textContent = preventive.completedAt ? dateTimeFormat.format(preventive.completedAt) : '—';

    const actions = document.createElement('div');
    actions.className = 'form-actions';
    if (preventive.status === 'ASSIGNED') {
      actions.append(preventiveAction('Iniciar', preventive, () => startPreventive(row, preventive.id)));
    } else if (preventive.status === 'IN_PROGRESS') {
      const hasWork = Boolean(preventive.workPerformed?.trim());
      const label = hasWork ? 'Editar trabajo' : 'Registrar trabajo';
      actions.append(preventiveAction(label, preventive, () => openWorkDialog(row, preventive, label)));
      actions.append(preventiveAction('Comunicar incidencia', preventive, () => {
        if (!busy) {
          notice.hidden = true;
          return incidentReporter.open(preventive);
        }
      }));
      if (hasWork) {
        actions.append(preventiveAction('Completar', preventive, () => completePreventive(row, preventive.id)));
      }
    }
    actions.append(incidentLinks.button(preventive));
    row.insertCell().append(actions);
  }

  function openWorkDialog(row, preventive, label) {
    if (busy) {
      return;
    }

    editedWork = { row, id: preventive.id };
    workTitle.textContent = label;
    workReference.textContent = `${preventive.preventiveCode} · ${preventive.planName}`;
    workReport.value = preventive.workPerformed ?? '';
    workMessage.textContent = '';
    notice.hidden = true;
    workDialog.showModal();
  }

  cancelWork.addEventListener('click', () => workDialog.close());
  workDialog.addEventListener('cancel', (event) => {
    if (busy) {
      event.preventDefault();
    }
  });
  workDialog.addEventListener('close', () => workForm.reset());

  workForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (busy) {
      return;
    }

    const workPerformed = workReport.value.trim();
    if (!workPerformed) {
      workMessage.textContent = 'Describe el trabajo realizado antes de guardar.';
      return;
    }

    setControlsBusy(true);
    workMessage.textContent = 'Guardando trabajo…';
    try {
      const { data: preventive } = await preventivesApi.recordWorkPerformed({
        id: editedWork.id,
        recordPreventiveWorkRequest: { workPerformed },
      });
      workDialog.close();
      renderRow(editedWork.row, preventive);
      notice.hidden = false;
      notice.textContent = `Trabajo guardado en ${preventive.preventiveCode}.`;
    } catch (error) {
      workMessage.textContent = await apiErrorMessage(error, 'No se ha podido guardar el trabajo realizado.');
    } finally {
      setControlsBusy(false);
    }
  });

  async function startPreventive(row, id) {
    if (busy) {
      return;
    }

    setControlsBusy(true);
    notice.hidden = false;
    notice.textContent = 'Iniciando preventivo…';
    try {
      const { data: preventive } = await preventivesApi.startPreventive({ id });
      renderRow(row, preventive);
      notice.textContent = `Preventivo ${preventive.preventiveCode} iniciado.`;
    } catch (error) {
      notice.textContent = await apiErrorMessage(error, 'No se ha podido iniciar el preventivo.');
    } finally {
      setControlsBusy(false);
    }
  }

  async function completePreventive(row, id) {
    if (busy) {
      return;
    }

    setControlsBusy(true);
    notice.hidden = false;
    notice.textContent = 'Completando preventivo…';
    try {
      const { data: preventive } = await preventivesApi.completePreventive({ id });
      renderRow(row, preventive);
      notice.textContent = `Preventivo ${preventive.preventiveCode} completado.`;
    } catch (error) {
      notice.textContent = await apiErrorMessage(error, 'No se ha podido completar el preventivo.');
    } finally {
      setControlsBusy(false);
    }
  }

  async function load(page) {
    incidentLinks.cancel();
    setControlsBusy(true);
    message.textContent = 'Cargando mis preventivos…';

    try {
      const [{ data }] = await Promise.all([
        preventivesApi.findPreventivesByAuthenticatedAssignedInspector({ page }),
        loadStatusLabels(preventivesApi, statusLabels),
      ]);
      currentPage = data.page;
      totalPages = data.totalPages;
      incidentLinks.reset();
      rows.replaceChildren();

      for (const preventive of data.content) {
        renderRow(rows.insertRow(), preventive);
      }

      table.hidden = data.content.length === 0;
      pagination.hidden = totalPages <= 1;
      message.textContent = totalPages === 0
        ? 'No tienes preventivos asignados.'
        : `Página ${currentPage + 1} de ${totalPages}.`;
      void incidentLinks.check();
    } catch {
      message.textContent = 'No se ha podido cargar el listado de preventivos asignados.';
    } finally {
      setControlsBusy(false);
    }
  }

  previous.addEventListener('click', () => load(currentPage - 1));
  next.addEventListener('click', () => load(currentPage + 1));

  return {
    load: () => load(currentPage),
    reset() {
      currentPage = 0;
      totalPages = 0;
      editedWork = undefined;
      incidentLinks.reset();
      incidentReporter.reset();
      if (workDialog.open) {
        workDialog.close();
      }
      workForm.reset();
      rows.replaceChildren();
      table.hidden = true;
      pagination.hidden = true;
      message.textContent = '';
      notice.hidden = true;
    },
  };
}
