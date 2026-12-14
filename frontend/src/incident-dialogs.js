import { apiErrorMessage } from './api/errors';
import { IncidenciasApi, IncidenciasDePreventivosApi, UsuariosApi } from './api/generated';
import { collectPages } from './api/pagination';
import { personName } from './format';

export function createIncidentActionDialog(configuration, onBusy, {
  prefix, label, canPerform, emptyMessage, pendingMessage, errorMessage, submit, result,
}) {
  const api = new IncidenciasApi(configuration);
  const dialog = document.querySelector(`#${prefix}`);
  const reference = document.querySelector(`#${prefix}-reference`);
  const form = document.querySelector(`#${prefix}-form`);
  const field = document.querySelector(`#${prefix}-text`);
  const save = form.querySelector('button[type="submit"]');
  const cancel = document.querySelector(`#${prefix}-cancel`);
  const message = document.querySelector(`#${prefix}-message`);
  const controls = field ? [save, field, cancel] : [save, cancel];
  let selection;
  let saving = false;

  function setSaving(value) {
    saving = value;
    for (const control of controls) {
      control.disabled = value;
    }
    onBusy(value);
  }

  function reset() {
    selection = undefined;
    form.reset();
    message.textContent = '';
    if (dialog.open) {
      dialog.close();
    }
  }

  cancel.addEventListener('click', reset);
  dialog.addEventListener('cancel', (event) => {
    if (saving) {
      event.preventDefault();
    }
  });
  dialog.addEventListener('close', () => {
    if (!dialog.open) {
      reset();
    }
  });
  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (saving || !selection || !canPerform(selection.incident)) {
      return;
    }

    const text = field?.value.trim();
    if (field && !text) {
      message.textContent = emptyMessage;
      field.focus();
      return;
    }

    const { incident, notice, updateSummary } = selection;
    message.textContent = pendingMessage;
    setSaving(true);
    try {
      const { data } = await submit(api, incident.id, text);
      const outcome = result(data, incident);
      reset();
      if (outcome.updated) {
        updateSummary(outcome.updated);
      }
      notice.textContent = outcome.message;
    } catch (error) {
      message.textContent = await apiErrorMessage(error, errorMessage);
    } finally {
      setSaving(false);
    }
  });

  return {
    reset,
    action(incident, updateSummary, notice) {
      if (!canPerform(incident)) {
        return;
      }

      const button = document.createElement('button');
      button.type = 'button';
      button.className = 'btn btn-sm btn-outline-secondary';
      button.textContent = label;
      button.setAttribute('aria-label', `${label}: ${incident.incidentCode}`);
      button.addEventListener('click', () => {
        if (!dialog.open && canPerform(incident)) {
          reset();
          selection = { incident, notice, updateSummary };
          reference.textContent = incident.incidentCode;
          dialog.showModal();
        }
      });
      return button;
    },
  };
}

export function createIncidentTechnicianAssignment(configuration, onBusy, getViewer) {
  const incidentsApi = new IncidenciasApi(configuration);
  const usersApi = new UsuariosApi(configuration);
  const assignTitle = 'Asignar técnico';
  const reassignTitle = 'Reasignar técnico';
  const assignment = createIncidentAssignmentDialog(usersApi, onBusy, {
    prefix: 'assign-technician',
    role: 'ROLE_MAINTENANCE_TECHNICIAN',
    currentLabel: 'Técnico actual',
    assignTitle,
    reassignTitle,
    candidatesLabel: 'técnicos habilitados',
    getAssignee: (incident) => incident.assignedTechnician,
    saveAssignment: (id, maintenanceTechnicianId) => incidentsApi.assignMaintenanceTechnicianToIncident({
      id, assignMaintenanceTechnicianToIncidentRequest: { maintenanceTechnicianId },
    }),
  });

  function canAssign(incident) {
    const viewer = getViewer();
    return viewer?.role.code === 'ROLE_INSPECTOR'
      && viewer.id === incident.responsibleInspector?.id
      && ['OPEN', 'ASSIGNED', 'IN_PROGRESS'].includes(incident.status.code);
  }

  return {
    reset: assignment.reset,
    action(incident, onUpdated, message) {
      if (!canAssign(incident)) {
        return;
      }

      let current = incident;
      const button = document.createElement('button');
      button.type = 'button';
      button.className = 'btn btn-sm btn-outline-secondary';

      function updateButton() {
        const label = current.assignedTechnician ? reassignTitle : assignTitle;
        button.textContent = label;
        button.setAttribute('aria-label', `${label} de ${current.incidentCode}`);
      }

      updateButton();
      button.addEventListener('click', () => {
        if (canAssign(current)) {
          return assignment.open(current, (updated) => {
            const action = current.assignedTechnician ? 'reasignada' : 'asignada';
            current = updated;
            onUpdated(updated);
            updateButton();
            message.textContent = `Incidencia ${updated.incidentCode} ${action} a ${personName(updated.assignedTechnician)}.`;
          });
        }
      });
      return button;
    },
  };
}

export function createIncidentAssignmentDialog(usersApi, onBusy, {
  prefix, role, currentLabel, assignTitle, reassignTitle, candidatesLabel, getAssignee, saveAssignment,
}) {
  const dialog = document.querySelector(`#${prefix}`);
  const title = document.querySelector(`#${prefix}-title`);
  const reference = document.querySelector(`#${prefix}-incident`);
  const current = document.querySelector(`#${prefix}-current`);
  const form = document.querySelector(`#${prefix}-form`);
  const select = document.querySelector(`#${prefix}-user`);
  const cancel = document.querySelector(`#${prefix}-cancel`);
  const save = form.querySelector('button[type="submit"]');
  const message = document.querySelector(`#${prefix}-message`);
  let request;
  let selection;
  let saving = false;

  function reset() {
    request?.abort();
    request = undefined;
    selection = undefined;
    form.reset();
    select.options.length = 1;
    save.disabled = true;
    if (dialog.open) {
      dialog.close();
    }
  }

  cancel.addEventListener('click', reset);
  dialog.addEventListener('cancel', (event) => {
    if (saving) {
      event.preventDefault();
    }
  });
  dialog.addEventListener('close', () => {
    if (!dialog.open) {
      reset();
    }
  });

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (saving || save.disabled || !selection || !select.value) {
      return;
    }

    const { incident, onSaved } = selection;
    const assigneeId = Number(select.value);
    saving = true;
    save.disabled = true;
    select.disabled = true;
    cancel.disabled = true;
    message.textContent = 'Guardando…';
    onBusy(true);
    try {
      const { data } = await saveAssignment(incident.id, assigneeId);
      reset();
      onSaved(data);
    } catch (error) {
      message.textContent = await apiErrorMessage(error, 'No se ha podido guardar la asignación.');
      save.disabled = false;
    } finally {
      saving = false;
      select.disabled = false;
      cancel.disabled = false;
      onBusy(false);
    }
  });

  return {
    async open(incident, onSaved) {
      if (dialog.open) {
        return;
      }

      reset();
      selection = { incident, onSaved };
      reference.textContent = incident.incidentCode;
      const assignee = getAssignee(incident);
      const isReassignment = Boolean(assignee) || !assignTitle;
      title.textContent = isReassignment ? reassignTitle : assignTitle;
      save.textContent = isReassignment ? 'Guardar reasignación' : 'Guardar asignación';
      current.hidden = !assignee;
      current.textContent = assignee ? `${currentLabel}: ${personName(assignee)}` : '';
      const controller = new AbortController();
      request = controller;
      const { signal } = controller;
      message.textContent = `Cargando ${candidatesLabel}…`;
      dialog.showModal();
      try {
        const candidates = await collectPages((page) => usersApi.findActiveUsersByRole(
          { role, page, size: 100 }, { signal },
        ));
        if (signal.aborted) {
          return;
        }

        for (const candidate of candidates) {
          if (candidate.id !== assignee?.id) {
            select.add(new Option(`${personName(candidate)} (${candidate.email})`, String(candidate.id)));
          }
        }
        save.disabled = select.options.length <= 1;
        message.textContent = save.disabled ? `No hay ${assignee ? 'otros ' : ''}${candidatesLabel}.` : '';
      } catch (error) {
        const text = await apiErrorMessage(error, `No se han podido cargar los ${candidatesLabel}.`);
        if (!signal.aborted) {
          message.textContent = text;
        }
      } finally {
        if (request === controller) {
          request = undefined;
        }
      }
    },
    reset,
  };
}

export function createIncidentReporter(configuration, { onBusy, onCreated }) {
  const incidentsApi = new IncidenciasApi(configuration);
  const preventiveIncidentsApi = new IncidenciasDePreventivosApi(configuration);
  const dialog = document.querySelector('#report-incident');
  const reference = document.querySelector('#report-incident-preventive');
  const form = document.querySelector('#report-incident-form');
  const severitySelect = document.querySelector('#report-incident-severity');
  const submit = form.querySelector('button[type="submit"]');
  const cancel = document.querySelector('#cancel-report-incident');
  const message = document.querySelector('#report-incident-message');
  let selectedPreventiveId;
  let catalogRequest;
  let submitting = false;

  async function loadSeverities() {
    catalogRequest?.abort();
    catalogRequest = new AbortController();
    const { signal } = catalogRequest;
    submit.disabled = true;
    message.textContent = 'Cargando niveles de gravedad…';

    try {
      const { data: severities } = await incidentsApi.listAllSeverities({ signal });
      if (signal.aborted) {
        return;
      }

      for (const severity of severities) {
        severitySelect.add(new Option(severity.description, severity.code));
      }
      submit.disabled = severities.length === 0;
      message.textContent = severities.length === 0 ? 'No hay niveles de gravedad disponibles.' : '';
    } catch (error) {
      const errorMessage = await apiErrorMessage(error, 'No se ha podido cargar el catálogo de gravedad.');
      if (!signal.aborted) {
        message.textContent = errorMessage;
      }
    }
  }

  cancel.addEventListener('click', () => dialog.close());
  dialog.addEventListener('cancel', (event) => {
    if (submitting) {
      event.preventDefault();
    }
  });
  dialog.addEventListener('close', () => {
    if (!dialog.open) {
      catalogRequest?.abort();
      form.reset();
    }
  });

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (submit.disabled) {
      return;
    }

    const fields = new FormData(form);
    const description = fields.get('description').trim();
    if (!description) {
      message.textContent = 'Describe el problema detectado antes de comunicar la incidencia.';
      return;
    }

    submitting = true;
    submit.disabled = true;
    cancel.disabled = true;
    onBusy(true);
    message.textContent = 'Comunicando incidencia…';
    try {
      const { data: incident } = await preventiveIncidentsApi.createIncident({
        preventiveId: selectedPreventiveId,
        createIncidentRequest: { description, severity: fields.get('severity') },
      });
      dialog.close();
      onCreated(incident);
    } catch (error) {
      message.textContent = await apiErrorMessage(error, 'No se ha podido comunicar la incidencia.');
    } finally {
      submitting = false;
      submit.disabled = false;
      cancel.disabled = false;
      onBusy(false);
    }
  });

  return {
    open(preventive) {
      selectedPreventiveId = preventive.id;
      reference.textContent = `${preventive.preventiveCode} · ${preventive.planName}`;
      form.reset();
      message.textContent = '';
      submit.disabled = severitySelect.options.length <= 1;
      dialog.showModal();

      if (submit.disabled) {
        return loadSeverities();
      }
    },
    reset() {
      catalogRequest?.abort();
      if (dialog.open) {
        dialog.close();
      }
      form.reset();
    },
  };
}
