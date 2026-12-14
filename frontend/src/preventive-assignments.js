import { apiErrorMessage } from './api/errors';
import { AsignacionesDePlanesPreventivosApi, MquinasApi, parseDate, PlanesPreventivosApi, serializeDate } from './api/generated';
import { collectPages, lookupPage } from './api/pagination';

function assignmentSchedule(fields) {
  return {
    intervalDays: Number(fields.get('intervalDays')),
    noticeDays: Number(fields.get('noticeDays')),
    nextDueDate: parseDate(fields.get('nextDueDate')),
  };
}

export function createPreventiveAssignmentList(configuration, onBusy) {
  const assignmentsApi = new AsignacionesDePlanesPreventivosApi(configuration);
  const plansApi = new PlanesPreventivosApi(configuration);
  const machinesApi = new MquinasApi(configuration);
  const openCreateAssignment = document.querySelector('#open-create-assignment');
  const createDialog = document.querySelector('#create-assignment');
  const createForm = document.querySelector('#create-assignment-form');
  const planSelect = document.querySelector('#create-assignment-plan');
  const machineSelect = document.querySelector('#create-assignment-machine');
  const createButton = createForm.querySelector('button[type="submit"]');
  const cancelCreate = document.querySelector('#cancel-create-assignment');
  const createMessage = document.querySelector('#create-assignment-message');
  const editDialog = document.querySelector('#edit-assignment');
  const editTitle = document.querySelector('#edit-assignment-title');
  const editPlan = document.querySelector('#edit-assignment-plan');
  const editMachine = document.querySelector('#edit-assignment-machine');
  const editForm = document.querySelector('#edit-assignment-form');
  const editButton = editForm.querySelector('button[type="submit"]');
  const cancelEdit = document.querySelector('#cancel-edit-assignment');
  const editMessage = document.querySelector('#edit-assignment-message');
  const notice = document.querySelector('#assignments-notice');
  const filters = document.querySelector('#assignments-filters');
  const filterType = document.querySelector('#assignments-filter-type');
  const filterFields = filters.querySelectorAll('fieldset');
  const applyFilter = filters.querySelector('button[type="submit"]');
  const message = document.querySelector('#assignments-message');
  const table = document.querySelector('#assignments-table');
  const rows = document.querySelector('#assignments-rows');
  const pagination = document.querySelector('#assignments-pagination');
  const previous = document.querySelector('#assignments-previous');
  const next = document.querySelector('#assignments-next');
  let currentPage = 0;
  let totalPages = 0;
  let activeFilter = { type: 'all', value: '' };
  let optionsRequest;
  let controlsBusy = false;
  let editingAssignmentId;

  function setControlsBusy(busy) {
    onBusy(busy);
    controlsBusy = busy;
    openCreateAssignment.disabled = busy;
    createButton.disabled = busy || planSelect.options.length <= 1 || machineSelect.options.length <= 1;
    cancelCreate.disabled = busy;
    editButton.disabled = busy;
    cancelEdit.disabled = busy;
    applyFilter.disabled = busy;
    previous.disabled = busy || currentPage === 0;
    next.disabled = busy || currentPage + 1 >= totalPages;
  }

  const queries = {
    all: (_, page) => assignmentsApi.findAllPreventivePlanAssignments({ page }),
    active: (value, page) => assignmentsApi.findPreventivePlanAssignmentsByActive({ active: value === 'true', page }),
    machine: (value, page) => assignmentsApi.findPreventivePlanAssignmentsByMachineId({ machineId: Number(value), page }),
    plan: (value, page) => assignmentsApi.findPreventivePlanAssignmentsByPreventivePlanId({ preventivePlanId: Number(value), page }),
    code: (preventivePlanAssignmentCode) => lookupPage(assignmentsApi.findPreventivePlanAssignmentByCode({ preventivePlanAssignmentCode })),
    id: (value) => lookupPage(assignmentsApi.findPreventivePlanAssignmentById({ id: Number(value) })),
  };

  async function loadAssignments(page) {
    setControlsBusy(true);
    message.textContent = 'Cargando asignaciones preventivas…';

    try {
      const { data } = await queries[activeFilter.type](activeFilter.value, page);
      currentPage = data.page;
      totalPages = data.totalPages;
      rows.replaceChildren();

      for (const assignment of data.content) {
        const planLabel = `${assignment.preventivePlan.name} (${assignment.preventivePlan.preventivePlanCode})`;
        const machineLabel = `${assignment.machine.name} (${assignment.machine.assetCode})`;
        const row = rows.insertRow();
        row.insertCell().textContent = assignment.preventivePlanAssignmentCode;
        row.insertCell().textContent = planLabel;
        row.insertCell().textContent = machineLabel;
        row.insertCell().textContent = assignment.intervalDays;
        row.insertCell().textContent = assignment.noticeDays;
        row.insertCell().textContent = serializeDate(assignment.nextDueDate);
        row.insertCell().textContent = assignment.active ? 'Activa' : 'Inactiva';
        const action = document.createElement('button');
        action.type = 'button';
        action.className = 'btn btn-sm btn-outline-secondary';
        action.textContent = 'Editar';
        action.setAttribute('aria-label', `Editar asignación ${assignment.preventivePlanAssignmentCode}`);
        action.addEventListener('click', () => openAssignmentEditor(assignment, planLabel, machineLabel));
        row.insertCell().append(action);
      }

      table.hidden = data.content.length === 0;
      pagination.hidden = totalPages <= 1;
      message.textContent = totalPages === 0
        ? 'No se encontraron asignaciones preventivas.'
        : `Página ${currentPage + 1} de ${totalPages}.`;
    } catch {
      message.textContent = 'No se ha podido cargar el listado de asignaciones preventivas.';
    } finally {
      setControlsBusy(false);
    }
  }

  openCreateAssignment.addEventListener('click', async () => {
    optionsRequest?.abort();
    optionsRequest = new AbortController();
    const { signal } = optionsRequest;
    planSelect.options.length = 1;
    machineSelect.options.length = 1;
    createButton.disabled = true;
    createMessage.textContent = 'Cargando planes y máquinas…';
    notice.hidden = true;
    createDialog.showModal();

    try {
      const [plans, machines] = await Promise.all([
        collectPages((page) => plansApi.findPreventivePlansByActive({ active: true, page, size: 100 }, { signal })),
        collectPages((page) => machinesApi.findMachinesByStatus({ status: 'ACTIVE', page, size: 100 }, { signal })),
      ]);
      if (signal.aborted) {
        return;
      }

      for (const plan of plans) {
        planSelect.add(new Option(`${plan.name} (${plan.preventivePlanCode})`, String(plan.id)));
      }
      for (const machine of machines) {
        machineSelect.add(new Option(`${machine.name} (${machine.assetCode})`, String(machine.id)));
      }

      createMessage.textContent = plans.length && machines.length
        ? ''
        : 'Para crear una asignación debe haber un plan activo y una máquina en estado activo.';
      createButton.disabled = !plans.length || !machines.length;
    } catch (error) {
      if (!signal.aborted) {
        const errorMessage = await apiErrorMessage(error, 'No se han podido cargar los planes y las máquinas.');
        if (!signal.aborted) {
          createMessage.textContent = errorMessage;
        }
      }
    }
  });

  cancelCreate.addEventListener('click', () => createDialog.close());
  createDialog.addEventListener('cancel', (event) => {
    if (controlsBusy) {
      event.preventDefault();
    }
  });
  createDialog.addEventListener('close', () => {
    if (!createDialog.open) {
      optionsRequest?.abort();
      createForm.reset();
    }
  });

  createForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (createButton.disabled) {
      return;
    }

    const fields = new FormData(createForm);
    setControlsBusy(true);
    createMessage.textContent = 'Creando asignación preventiva…';

    try {
      const { data: assignment } = await assignmentsApi.createPreventivePlanAssignment({
        createPreventivePlanAssignmentRequest: {
          preventivePlanId: Number(fields.get('preventivePlanId')),
          machineId: Number(fields.get('machineId')),
          ...assignmentSchedule(fields),
        },
      });
      createDialog.close();
      notice.textContent = `Asignación creada. Código ${assignment.preventivePlanAssignmentCode}.`;
      notice.hidden = false;
      await loadAssignments(currentPage);
    } catch (error) {
      createMessage.textContent = await apiErrorMessage(error, 'No se ha podido crear la asignación preventiva.');
    } finally {
      setControlsBusy(false);
    }
  });

  function openAssignmentEditor(assignment, planLabel, machineLabel) {
    if (editButton.disabled) {
      return;
    }

    editingAssignmentId = assignment.id;
    editTitle.textContent = `Editar asignación ${assignment.preventivePlanAssignmentCode}`;
    editPlan.textContent = planLabel;
    editMachine.textContent = machineLabel;
    editMessage.textContent = '';
    notice.hidden = true;
    editForm.elements.intervalDays.value = assignment.intervalDays;
    editForm.elements.noticeDays.value = assignment.noticeDays;
    editForm.elements.nextDueDate.value = serializeDate(assignment.nextDueDate);
    editForm.elements.active.checked = assignment.active;
    editDialog.showModal();
  }

  cancelEdit.addEventListener('click', () => editDialog.close());
  editDialog.addEventListener('cancel', (event) => {
    if (editButton.disabled) {
      event.preventDefault();
    }
  });

  editForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const fields = new FormData(editForm);
    setControlsBusy(true);
    editMessage.textContent = 'Guardando cambios…';

    try {
      const { data: assignment } = await assignmentsApi.updatePreventivePlanAssignment({
        id: editingAssignmentId,
        updatePreventivePlanAssignmentRequest: { ...assignmentSchedule(fields), active: fields.has('active') },
      });
      editDialog.close();
      notice.textContent = `Cambios guardados para ${assignment.preventivePlanAssignmentCode}.`;
      notice.hidden = false;
      await loadAssignments(0);
    } catch (error) {
      editMessage.textContent = await apiErrorMessage(error, 'No se ha podido actualizar la asignación preventiva.');
    } finally {
      setControlsBusy(false);
    }
  });

  filterType.addEventListener('change', () => {
    for (const field of filterFields) {
      const visible = field.dataset.assignmentFilters.split(' ').includes(filterType.value);
      field.hidden = !visible;
      field.disabled = !visible;
    }
  });

  filters.addEventListener('submit', (event) => {
    event.preventDefault();
    const fields = new FormData(filters);
    const type = fields.get('type');
    const value = fields.get('value')?.trim() ?? '';
    if (type !== 'all' && value === '') {
      message.textContent = 'Introduce un valor para la búsqueda.';
      return;
    }

    activeFilter = { type, value };
    currentPage = 0;
    totalPages = 0;
    table.hidden = true;
    pagination.hidden = true;
    return loadAssignments(0);
  });

  previous.addEventListener('click', () => loadAssignments(currentPage - 1));
  next.addEventListener('click', () => loadAssignments(currentPage + 1));

  return {
    load() {
      if (!applyFilter.disabled) {
        return loadAssignments(currentPage);
      }
    },
    reset() {
      currentPage = 0;
      totalPages = 0;
      activeFilter = { type: 'all', value: '' };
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
