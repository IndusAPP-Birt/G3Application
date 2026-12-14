import { apiErrorMessage } from './api/errors';
import { IncidenciasApi, IncidenciasDePreventivosApi } from './api/generated';
import { personName } from './format';

export function createPreventiveIncidentList(configuration, onBusy, getViewer, technicianAssignment) {
  const api = new IncidenciasDePreventivosApi(configuration);
  const incidentsApi = new IncidenciasApi(configuration);
  const dialog = document.querySelector('#preventive-incidents');
  const title = document.querySelector('#preventive-incidents-title');
  const reference = document.querySelector('#preventive-incidents-reference');
  const message = document.querySelector('#preventive-incidents-message');
  const table = document.querySelector('#preventive-incidents-table');
  const rows = document.querySelector('#preventive-incidents-rows');
  const pagination = document.querySelector('#preventive-incidents-pagination');
  const previous = document.querySelector('#preventive-incidents-previous');
  const next = document.querySelector('#preventive-incidents-next');
  const close = document.querySelector('#close-preventive-incidents');
  const list = document.querySelector('#preventive-incidents-list');
  const detail = document.querySelector('#preventive-incident-detail');
  const detailTitle = document.querySelector('#preventive-incident-detail-title');
  const detailMessage = document.querySelector('#preventive-incident-detail-message');
  const detailContent = document.querySelector('#preventive-incident-detail-content');
  const actionTable = document.querySelector('#preventive-incident-actions');
  const actionRows = document.querySelector('#preventive-incident-action-rows');
  const noActions = document.querySelector('#preventive-incident-no-actions');
  const back = document.querySelector('#back-to-preventive-incidents');
  const resolutionLabel = document.querySelector('#preventive-incident-resolution-label');
  const closureLabel = document.querySelector('#preventive-incident-closure-label');
  const rejectedLabel = document.querySelector('#preventive-incident-rejected-label');
  const rejectionReasonLabel = document.querySelector('#preventive-incident-rejection-reason-label');
  const detailFields = Object.fromEntries(
    ['description', 'status', 'severity', 'reporter', 'inspector', 'technician', 'created', 'assigned', 'started',
      'resolved', 'closed', 'rejected', 'rejection-reason']
      .map((field) => [field, document.querySelector(`#preventive-incident-${field}`)]),
  );
  const dateTimeFormat = new Intl.DateTimeFormat('es-ES', { dateStyle: 'short', timeStyle: 'short' });
  let selectedPreventiveId;
  let currentPage = 0;
  let totalPages = 0;
  let request;
  let detailButton;

  function cancelRequest() {
    if (request) {
      const pending = request;
      request = undefined;
      pending.abort();
      onBusy(false);
    }
  }

  function clearDetail() {
    detail.hidden = true;
    detailContent.hidden = true;
    detailMessage.textContent = '';
    actionRows.replaceChildren();
    for (const field of Object.values(detailFields)) {
      field.textContent = '';
    }
  }

  function reset() {
    if (dialog.open) {
      dialog.close();
    }
    rows.replaceChildren();
    table.hidden = true;
    pagination.hidden = true;
    reference.textContent = '';
    message.textContent = '';
    detailButton = undefined;
    list.hidden = false;
    clearDetail();
    cancelRequest();
  }

  async function load(page) {
    if (request || !dialog.open) {
      return;
    }

    const controller = new AbortController();
    request = controller;
    const { signal } = controller;
    previous.disabled = true;
    next.disabled = true;
    message.textContent = 'Cargando incidencias…';
    onBusy(true);

    try {
      const { data } = await api.findAllIncidentsByPreventiveId({ preventiveId: selectedPreventiveId, page }, { signal });
      if (signal.aborted || !dialog.open) {
        return;
      }

      currentPage = data.page;
      totalPages = data.totalPages;
      rows.replaceChildren();

      for (const incident of data.content) {
        const row = rows.insertRow();
        row.insertCell().textContent = incident.incidentCode;
        row.insertCell().textContent = incident.description;
        row.insertCell().textContent = incident.severity.description;
        const statusCell = row.insertCell();
        statusCell.textContent = incident.status.description;
        row.insertCell().textContent = personName(incident.responsibleInspector);
        const actions = document.createElement('div');
        actions.className = 'form-actions';
        const viewer = getViewer();
        if (viewer && (viewer.role.code === 'ROLE_ADMINISTRATOR'
          || viewer.id === incident.reportedByInspector?.id
          || viewer.id === incident.responsibleInspector?.id)) {
          const button = document.createElement('button');
          button.type = 'button';
          button.className = 'btn btn-sm btn-outline-secondary';
          button.textContent = 'Ver detalle';
          button.setAttribute('aria-label', `Ver detalle de ${incident.incidentCode}`);
          button.addEventListener('click', () => openDetail(incident, button));
          actions.append(button);
        }
        const assign = technicianAssignment.action(incident, (updated) => {
          statusCell.textContent = updated.status.description;
        }, message);
        if (assign) {
          actions.append(assign);
        }
        row.insertCell().append(actions);
      }

      table.hidden = data.content.length === 0;
      pagination.hidden = totalPages <= 1;
      message.textContent = data.content.length === 0
        ? 'Este preventivo no tiene incidencias.'
        : `Página ${currentPage + 1} de ${totalPages}.`;
    } catch (error) {
      const errorMessage = await apiErrorMessage(error, 'No se han podido cargar las incidencias del preventivo.');
      if (!signal.aborted && dialog.open) {
        message.textContent = errorMessage;
      }
    } finally {
      if (request === controller) {
        request = undefined;
        previous.disabled = currentPage === 0;
        next.disabled = currentPage + 1 >= totalPages;
        onBusy(false);
      }
    }
  }

  function renderDetail(incident, highlightedActionCode) {
    resolutionLabel.hidden = !incident.resolvedAt;
    detailFields.resolved.hidden = !incident.resolvedAt;
    closureLabel.hidden = !incident.closedAt;
    detailFields.closed.hidden = !incident.closedAt;
    rejectedLabel.hidden = !incident.resolutionRejectedAt;
    detailFields.rejected.hidden = !incident.resolutionRejectedAt;
    rejectionReasonLabel.hidden = !incident.resolutionRejectedReason;
    detailFields['rejection-reason'].hidden = !incident.resolutionRejectedReason;
    const values = {
      description: incident.description,
      status: incident.status.description,
      severity: incident.severity.description,
      reporter: personName(incident.reportedByInspector),
      inspector: personName(incident.responsibleInspector),
      technician: personName(incident.assignedTechnician),
      created: incident.createdAt ? dateTimeFormat.format(incident.createdAt) : '—',
      assigned: incident.assignedAt ? dateTimeFormat.format(incident.assignedAt) : '—',
      started: incident.startedAt ? dateTimeFormat.format(incident.startedAt) : '—',
      resolved: incident.resolvedAt ? dateTimeFormat.format(incident.resolvedAt) : '',
      closed: incident.closedAt ? dateTimeFormat.format(incident.closedAt) : '',
      rejected: incident.resolutionRejectedAt ? dateTimeFormat.format(incident.resolutionRejectedAt) : '',
      'rejection-reason': incident.resolutionRejectedReason ?? '',
    };
    for (const [field, value] of Object.entries(values)) {
      detailFields[field].textContent = value;
    }

    const actions = incident.incidentActions ?? [];
    actionRows.replaceChildren();
    for (const action of actions) {
      const row = actionRows.insertRow();
      const codeCell = row.insertCell();
      if (highlightedActionCode && action.incidentActionCode === highlightedActionCode) {
        row.className = 'highlighted-incident-action';
        const mark = document.createElement('mark');
        mark.textContent = action.incidentActionCode;
        codeCell.append(mark);
      } else {
        codeCell.textContent = action.incidentActionCode ?? '—';
      }
      row.insertCell().textContent = action.createdAt ? dateTimeFormat.format(action.createdAt) : '—';
      row.insertCell().textContent = personName(action.performedByTechnician);
      const work = row.insertCell();
      work.textContent = action.workPerformed;
      work.className = 'incident-work-text';
    }
    noActions.hidden = actions.length > 0;
    actionTable.hidden = actions.length === 0;
    detailContent.hidden = false;
  }

  async function openDetail(incident, button, {
    find = (signal) => incidentsApi.findIncidentById({ id: incident.id }, { signal }),
    highlightedActionCode,
  } = {}) {
    if (request) {
      return;
    }

    const controller = new AbortController();
    request = controller;
    const { signal } = controller;
    detailButton = button;
    list.hidden = true;
    detail.hidden = false;
    detailTitle.textContent = incident.incidentCode ? `Incidencia ${incident.incidentCode}` : 'Incidencia';
    detailMessage.textContent = 'Cargando detalle…';
    (back.hidden ? close : back).focus();
    onBusy(true);

    try {
      const { data } = await find(signal);
      if (!signal.aborted && dialog.open) {
        detailTitle.textContent = `Incidencia ${data.incidentCode}`;
        if (back.hidden) {
          reference.textContent = data.preventive?.preventiveCode ?? '';
        }
        renderDetail(data, highlightedActionCode);
        detailMessage.textContent = '';
      }
    } catch (error) {
      const errorMessage = await apiErrorMessage(error, 'No se ha podido cargar el detalle de la incidencia.');
      if (!signal.aborted && dialog.open) {
        detailMessage.textContent = errorMessage;
      }
    } finally {
      if (request === controller) {
        request = undefined;
        onBusy(false);
      }
    }
  }

  back.addEventListener('click', () => {
    clearDetail();
    list.hidden = false;
    detailButton?.focus();
    cancelRequest();
  });

  close.addEventListener('click', () => dialog.close());
  dialog.addEventListener('close', () => {
    if (!dialog.open) {
      reset();
    }
  });
  previous.addEventListener('click', () => load(currentPage - 1));
  next.addEventListener('click', () => load(currentPage + 1));

  return {
    open(preventive) {
      reset();
      title.textContent = 'Incidencias del preventivo';
      back.hidden = false;
      selectedPreventiveId = preventive.id;
      currentPage = 0;
      totalPages = 0;
      reference.textContent = `${preventive.preventiveCode} · ${preventive.planName}`;
      dialog.showModal();
      return load(0);
    },
    openIncident(incident, highlightedActionCode) {
      reset();
      title.textContent = 'Detalle de incidencia';
      back.hidden = true;
      reference.textContent = incident.preventive?.preventiveCode ?? '';
      dialog.showModal();
      return openDetail(incident, undefined, { highlightedActionCode });
    },
    searchIncident(query) {
      if (typeof query !== 'number' && !/^INC\d{7}$/i.test(query)) {
        return;
      }

      reset();
      title.textContent = 'Detalle de incidencia';
      back.hidden = true;
      dialog.showModal();
      const find = typeof query === 'number'
        ? (signal) => incidentsApi.findIncidentById({ id: query }, { signal })
        : (signal) => incidentsApi.findIncidentByCode({ incidentCode: query.toUpperCase() }, { signal });
      return openDetail({}, undefined, { find });
    },
    reset,
  };
}
