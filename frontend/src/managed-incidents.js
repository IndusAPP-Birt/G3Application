import { apiErrorMessage } from './api/errors';
import { IncidenciasApi, UsuariosApi } from './api/generated';
import { collectPages, lookupPage } from './api/pagination';
import { personName } from './format';
import { createIncidentActionDialog, createIncidentAssignmentDialog } from './incident-dialogs';

export function createManagedIncidentList(configuration, onBusy, { openIncident, searchIncident }, technicianAssignment, getViewer) {
  function canReviewResolution(incident) {
    const viewer = getViewer();
    return viewer?.role.code === 'ROLE_INSPECTOR'
      && viewer.id === incident.responsibleInspector?.id
      && incident.status.code === 'RESOLVED';
  }

  const rejection = createIncidentActionDialog(configuration, onBusy, {
    prefix: 'reject-incident-resolution',
    label: 'Rechazar resolución',
    canPerform: canReviewResolution,
    emptyMessage: 'Indica el motivo del rechazo.',
    pendingMessage: 'Rechazando resolución…',
    errorMessage: 'No se ha podido rechazar la resolución.',
    submit: (api, id, reason) => api.rejectIncidentResolution({
      id, rejectIncidentResolutionRequest: { reason },
    }),
    result: (updated) => ({
      updated, message: `Resolución de ${updated.incidentCode} rechazada. La incidencia vuelve a estar en progreso.`,
    }),
  });
  const closure = createIncidentActionDialog(configuration, onBusy, {
    prefix: 'close-incident',
    label: 'Cerrar incidencia',
    canPerform: canReviewResolution,
    pendingMessage: 'Cerrando incidencia…',
    errorMessage: 'No se ha podido cerrar la incidencia.',
    submit: (api, id) => api.closeIncident({ id }),
    result: (updated) => ({ updated, message: `Incidencia ${updated.incidentCode} cerrada.` }),
  });
  const inbox = createIncidentInbox(configuration, onBusy, openIncident, 'managed-incidents',
    (api, page) => api.findIncidentsByResponsibleInspectorEmail({ page }),
    'No tienes incidencias a tu cargo.', {
      searchDetail: searchIncident,
      extraActions: [technicianAssignment.action, rejection.action, closure.action],
    });

  return {
    load: inbox.load,
    reset() {
      rejection.reset();
      closure.reset();
      inbox.reset();
    },
  };
}

export function createReportedIncidentList(configuration, onBusy, { openIncident, searchIncident }, technicianAssignment) {
  return createIncidentInbox(configuration, onBusy, openIncident, 'reported-incidents',
    (api, page) => api.findIncidentsByReportedByInspectorEmail({ page }),
    'Todavía no has comunicado ninguna incidencia.', { searchDetail: searchIncident, extraActions: [technicianAssignment.action] });
}

export function createAssignedIncidentList(configuration, onBusy, { openIncident, searchIncident }, getViewer) {
  function isAssignedTechnician(incident) {
    const viewer = getViewer();
    return viewer?.role.code === 'ROLE_MAINTENANCE_TECHNICIAN'
      && viewer.id === incident.assignedTechnician?.id;
  }

  const recorder = createIncidentActionDialog(configuration, onBusy, {
    prefix: 'record-incident-action',
    label: 'Registrar actuación',
    canPerform: (incident) => isAssignedTechnician(incident) && incident.status.code === 'IN_PROGRESS',
    emptyMessage: 'Describe el trabajo realizado antes de guardar.',
    pendingMessage: 'Guardando actuación…',
    errorMessage: 'No se ha podido registrar la actuación.',
    submit: (api, id, workPerformed) => api.recordWorkPerformed1({
      id, recordIncidentActionRequest: { workPerformed },
    }),
    result: (action, incident) => ({
      message: `Actuación ${action.incidentActionCode} registrada en ${incident.incidentCode}.`,
    }),
  });
  const inbox = createIncidentInbox(configuration, onBusy, openIncident, 'assigned-incidents',
    (api, page) => api.findIncidentsByAssignedTechnicianEmail({ page }),
    'No tienes incidencias asignadas.', {
      searchDetail: searchIncident,
      canTransition: isAssignedTechnician,
      transitions: {
        ASSIGNED: {
          label: 'Iniciar incidencia',
          pending: 'Iniciando incidencia…',
          success: (incident) => `Incidencia ${incident.incidentCode} iniciada.`,
          error: 'No se ha podido iniciar la incidencia.',
          submit: (api, id) => api.startIncident({ id }),
        },
        IN_PROGRESS: {
          label: 'Resolver incidencia',
          pending: 'Resolviendo incidencia…',
          success: (incident) => `Incidencia ${incident.incidentCode} resuelta.`,
          error: 'No se ha podido resolver la incidencia.',
          submit: (api, id) => api.resolveIncident({ id }),
        },
      },
      extraActions: [recorder.action],
    });

  return {
    load: inbox.load,
    reset() {
      recorder.reset();
      inbox.reset();
    },
  };
}

export function createAdminIncidentList(configuration, onBusy, { openIncident }) {
  const incidentsApi = new IncidenciasApi(configuration);
  const usersApi = new UsuariosApi(configuration);
  const form = document.querySelector('#incidents-filters');
  const filterType = document.querySelector('#incidents-filter-type');
  const filterFields = form.querySelectorAll('fieldset');
  const filterMessage = document.querySelector('#incidents-filter-message');
  const message = document.querySelector('#incidents-message');
  const apply = form.querySelector('button[type="submit"]');
  const reassignment = createIncidentAssignmentDialog(usersApi, onBusy, {
    prefix: 'reassign-responsible-inspector',
    role: 'ROLE_INSPECTOR',
    currentLabel: 'Responsable actual',
    reassignTitle: 'Reasignar inspector responsable',
    candidatesLabel: 'inspectores habilitados',
    getAssignee: (incident) => incident.responsibleInspector,
    saveAssignment: (id, inspectorId) => incidentsApi.reassignResponsibleInspector({
      id, reassignResponsibleInspectorRequest: { inspectorId },
    }),
  });
  const queries = {
    all: (api, page) => api.findAllIncidents({ page }),
    technician: (api, page, value) => api.findIncidentsByAssignedTechnicianId({ page, technicianId: Number(value) }),
    reporter: (api, page, value) => api.findIncidentsByReportedByInspectorId({ page, inspectorId: Number(value) }),
    status: (api, page, value) => api.findIncidentsByStatus({ page, status: value }),
    severity: (api, page, value) => api.findIncidentsBySeverity({ page, severity: value }),
    code: (api, _, value) => lookupPage(api.findIncidentByCode({ incidentCode: value.toUpperCase() })),
    id: (api, _, value) => lookupPage(api.findIncidentById({ id: Number(value) })),
    'action-code': (api, _, value) => lookupPage(findIncidentByActionCode(api, value)),
  };

  async function findIncidentByActionCode(api, code) {
    const { data: action } = await api.findIncidentActionByCode({ incidentActionCode: code.toUpperCase() });
    const { data } = await api.findIncidentById({ id: action.incidentId });
    return { data, actionCode: action.incidentActionCode };
  }

  const peopleRoles = {
    technician: 'ROLE_MAINTENANCE_TECHNICIAN',
    reporter: 'ROLE_INSPECTOR',
  };
  const loadOptions = {
    status: async (signal) => (await incidentsApi.listAllStatuses1({ signal })).data,
    severity: async (signal) => (await incidentsApi.listAllSeverities({ signal })).data,
  };

  async function loadPeople(role, signal) {
    const people = await collectPages((page) => usersApi.findUsersByRole({ role, page, size: 100 }, { signal }));
    return people.map((user) => {
      return { code: String(user.id), description: `${personName(user)} (${user.email})` };
    }).sort((first, second) => first.description.localeCompare(second.description, 'es'));
  }

  let activeFilter = { type: 'all', value: '' };
  let catalogRequest;
  let listLoading = false;

  function updateFilterControls() {
    filterType.disabled = listLoading;
    apply.disabled = listLoading || Boolean(catalogRequest);
  }

  const inbox = createIncidentInbox(configuration, (busy) => {
    listLoading = busy;
    updateFilterControls();
    onBusy(busy);
  }, openIncident, 'incidents',
  (api, page) => queries[activeFilter.type](api, page, activeFilter.value),
  'No hay incidencias para esta consulta.', {
    extraActions: [(incident, updateSummary) => {
      if (incident.status.code === 'CLOSED') {
        return;
      }

      let current = incident;
      const button = document.createElement('button');
      button.type = 'button';
      button.className = 'btn btn-sm btn-outline-secondary';
      button.textContent = 'Reasignar inspector responsable';
      button.setAttribute('aria-label', `Reasignar inspector responsable de ${incident.incidentCode}`);
      button.addEventListener('click', () => {
        if (!listLoading) {
          return reassignment.open(current, (updated) => {
            current = updated;
            updateSummary(updated);
            message.textContent = `${personName(updated.responsibleInspector)} es el nuevo inspector responsable de ${updated.incidentCode}.`;
          });
        }
      });
      return button;
    }],
  });

  function showFilterField() {
    for (const field of filterFields) {
      field.hidden = field.dataset.filter !== filterType.value;
      field.disabled = field.hidden;
    }
  }

  filterType.addEventListener('change', async () => {
    catalogRequest?.abort();
    catalogRequest = undefined;
    showFilterField();
    filterMessage.textContent = '';
    updateFilterControls();
    const type = filterType.value;
    const role = peopleRoles[type];
    if (!role && !loadOptions[type]) {
      return;
    }
    const select = document.querySelector(`#incidents-filter-${type}`);
    if (!role && select.options.length > 1) {
      return;
    }

    const controller = new AbortController();
    catalogRequest = controller;
    const { signal } = controller;
    const previousValue = select.value;
    select.options.length = 1;
    updateFilterControls();
    filterMessage.textContent = 'Cargando opciones…';
    try {
      const data = role ? await loadPeople(role, signal) : await loadOptions[type](signal);
      if (!signal.aborted) {
        for (const option of data) {
          select.add(new Option(option.description, option.code));
        }
        select.value = data.some((option) => option.code === previousValue) ? previousValue : '';
        filterMessage.textContent = data.length ? '' : 'No hay opciones disponibles.';
      }
    } catch (error) {
      const message = await apiErrorMessage(error, 'No se han podido cargar las opciones del filtro.');
      if (!signal.aborted) {
        filterMessage.textContent = message;
      }
    } finally {
      if (catalogRequest === controller) {
        catalogRequest = undefined;
        updateFilterControls();
      }
    }
  });

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    if (apply.disabled) {
      return;
    }
    const fields = new FormData(form);
    const type = fields.get('type');
    const value = fields.get('value')?.trim() ?? '';
    activeFilter = { type, value };
    inbox.resetResults();
    return inbox.load();
  });

  return {
    load: inbox.load,
    reset() {
      catalogRequest?.abort();
      catalogRequest = undefined;
      activeFilter = { type: 'all', value: '' };
      form.reset();
      showFilterField();
      filterMessage.textContent = '';
      updateFilterControls();
      reassignment.reset();
      inbox.reset();
    },
  };
}

function createIncidentInbox(configuration, onBusy, showDetail, prefix, fetchPage, emptyMessage, {
  searchDetail,
  canTransition,
  transitions,
  extraActions = [],
} = {}) {
  const form = document.querySelector(`#${prefix}-search`);
  const search = form?.querySelector('button[type="submit"]');
  form?.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (busy) {
      return;
    }
    const value = document.querySelector(`#${prefix}-query`).value.trim();
    const id = Number(value);
    search.disabled = true;
    try {
      await searchDetail(Number.isSafeInteger(id) && id > 0 ? id : value);
    } finally {
      search.disabled = false;
    }
  });
  const api = new IncidenciasApi(configuration);
  const message = document.querySelector(`#${prefix}-message`);
  const table = document.querySelector(`#${prefix}-table`);
  const rows = document.querySelector(`#${prefix}-rows`);
  const pagination = document.querySelector(`#${prefix}-pagination`);
  const previous = document.querySelector(`#${prefix}-previous`);
  const next = document.querySelector(`#${prefix}-next`);
  let currentPage = 0;
  let totalPages = 0;
  let busy = false;

  function setBusy(value) {
    busy = value;
    previous.disabled = busy || currentPage === 0;
    next.disabled = busy || currentPage + 1 >= totalPages;
    if (search) {
      search.disabled = busy;
    }
    for (const button of rows.querySelectorAll('button')) {
      button.disabled = busy;
    }
    onBusy(busy);
  }

  function renderAssignment(status, technician, incident) {
    status.textContent = incident.status.description;
    const assigned = incident.assignedTechnician;
    technician.textContent = assigned ? personName(assigned) : 'Sin asignar';
  }

  async function transitionIncident(incident, transition) {
    if (busy || !canTransition(incident)) {
      return;
    }

    setBusy(true);
    message.textContent = transition.pending;
    try {
      const { data } = await transition.submit(api, incident.id);
      message.textContent = transition.success(data);
      return data;
    } catch (error) {
      message.textContent = await apiErrorMessage(error, transition.error);
    } finally {
      setBusy(false);
    }
  }

  async function load(page = currentPage) {
    if (busy) {
      return;
    }

    setBusy(true);
    message.textContent = 'Cargando incidencias…';

    try {
      const { data, actionCode } = await fetchPage(api, page);
      currentPage = data.page;
      totalPages = data.totalPages;
      rows.replaceChildren();

      for (const incident of data.content) {
        const row = rows.insertRow();
        row.insertCell().textContent = incident.incidentCode;
        row.insertCell().textContent = incident.preventive.preventiveCode;
        const description = row.insertCell();
        description.textContent = incident.description;
        description.className = 'incident-work-text';
        row.insertCell().textContent = incident.severity.description;
        const status = row.insertCell();
        const technician = row.insertCell();
        renderAssignment(status, technician, incident);

        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'btn btn-sm btn-outline-secondary';
        button.textContent = 'Ver detalle';
        button.setAttribute('aria-label', `Ver detalle de ${incident.incidentCode}`);
        button.addEventListener('click', () => {
          if (!busy) {
            return showDetail(incident, actionCode);
          }
        });
        const actions = document.createElement('div');
        actions.className = 'form-actions';
        let currentStatus = incident.status.code;

        function updateSummary(updated) {
          renderAssignment(status, technician, updated);
          if (currentStatus !== updated.status.code) {
            currentStatus = updated.status.code;
            renderActions(updated);
            button.focus();
          }
        }

        function renderActions(current) {
          actions.replaceChildren(button);
          for (const createAction of extraActions) {
            const extra = createAction(current, updateSummary, message);
            if (extra) {
              actions.append(extra);
            }
          }
          const transition = transitions?.[current.status.code];
          if (transition && canTransition(current)) {
            const action = document.createElement('button');
            action.type = 'button';
            action.className = 'btn btn-sm btn-outline-secondary';
            action.textContent = transition.label;
            action.setAttribute('aria-label', `${transition.label} ${current.incidentCode}`);
            action.addEventListener('click', async () => {
              const updated = await transitionIncident(current, transition);
              if (updated && actions.isConnected) {
                updateSummary(updated);
                actions.lastElementChild.focus();
              } else if (action.isConnected) {
                action.focus();
              }
            });
            actions.append(action);
          }
        }

        renderActions(incident);
        row.insertCell().append(actions);
      }

      table.hidden = data.content.length === 0;
      pagination.hidden = totalPages <= 1;
      message.textContent = data.content.length === 0
        ? emptyMessage
        : `Página ${currentPage + 1} de ${totalPages}.`;
    } catch (error) {
      rows.replaceChildren();
      table.hidden = true;
      pagination.hidden = true;
      message.textContent = await apiErrorMessage(error, 'No se han podido cargar las incidencias.');
    } finally {
      setBusy(false);
    }
  }

  function resetResults() {
    currentPage = 0;
    totalPages = 0;
    rows.replaceChildren();
    table.hidden = true;
    pagination.hidden = true;
  }

  previous.addEventListener('click', () => load(currentPage - 1));
  next.addEventListener('click', () => load(currentPage + 1));

  return {
    load,
    resetResults,
    reset() {
      form?.reset();
      resetResults();
      message.textContent = '';
    },
  };
}
