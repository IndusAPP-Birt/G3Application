import { apiErrorMessage } from './api/errors';
import { PlanesPreventivosApi } from './api/generated';
import { lookupPage } from './api/pagination';

function planFields(fields) {
  return {
    name: fields.get('name').trim(),
    description: fields.get('description').trim() || undefined,
  };
}

export function createPreventivePlanList(configuration, onBusy) {
  const plansApi = new PlanesPreventivosApi(configuration);
  const openCreatePlan = document.querySelector('#open-create-plan');
  const createDialog = document.querySelector('#create-plan');
  const createForm = document.querySelector('#create-plan-form');
  const createButton = createForm.querySelector('button[type="submit"]');
  const cancelCreate = document.querySelector('#cancel-create-plan');
  const createMessage = document.querySelector('#create-plan-message');
  const editDialog = document.querySelector('#edit-plan');
  const editTitle = document.querySelector('#edit-plan-title');
  const editForm = document.querySelector('#edit-plan-form');
  const editButton = editForm.querySelector('button[type="submit"]');
  const cancelEdit = document.querySelector('#cancel-edit-plan');
  const editMessage = document.querySelector('#edit-plan-message');
  const notice = document.querySelector('#plans-notice');
  const filters = document.querySelector('#plans-filters');
  const filterType = document.querySelector('#plans-filter-type');
  const filterFields = filters.querySelectorAll('fieldset');
  const applyFilter = filters.querySelector('button[type="submit"]');
  const message = document.querySelector('#plans-message');
  const table = document.querySelector('#plans-table');
  const rows = document.querySelector('#plans-rows');
  const pagination = document.querySelector('#plans-pagination');
  const previous = document.querySelector('#plans-previous');
  const next = document.querySelector('#plans-next');
  let currentPage = 0;
  let totalPages = 0;
  let activeFilter = { type: 'all', value: '' };
  let editingPlanId;

  const queries = {
    all: (_, page) => plansApi.findAllPreventivePlans({ page }),
    name: (name, page) => plansApi.findPreventivePlansByName({ name, page }),
    active: (value, page) => plansApi.findPreventivePlansByActive({ active: value === 'true', page }),
    code: (preventivePlanCode) => lookupPage(plansApi.findPreventivePlanByCode({ preventivePlanCode })),
    id: (value) => lookupPage(plansApi.findPreventivePlanById({ id: Number(value) })),
  };

  function setControlsBusy(busy) {
    onBusy(busy);
    openCreatePlan.disabled = busy;
    createButton.disabled = busy;
    cancelCreate.disabled = busy;
    editButton.disabled = busy;
    cancelEdit.disabled = busy;
    applyFilter.disabled = busy;
    previous.disabled = busy || currentPage === 0;
    next.disabled = busy || currentPage + 1 >= totalPages;
  }

  async function loadPlans(page) {
    setControlsBusy(true);
    message.textContent = 'Cargando planes preventivos…';

    try {
      const { data } = await queries[activeFilter.type](activeFilter.value, page);
      currentPage = data.page;
      totalPages = data.totalPages;
      rows.replaceChildren();

      for (const plan of data.content) {
        const row = rows.insertRow();
        row.insertCell().textContent = plan.preventivePlanCode;
        row.insertCell().textContent = plan.name;
        row.insertCell().textContent = plan.description ?? '—';
        row.insertCell().textContent = plan.active ? 'Activo' : 'Inactivo';
        const action = document.createElement('button');
        action.type = 'button';
        action.className = 'btn btn-sm btn-outline-secondary';
        action.textContent = 'Editar';
        action.setAttribute('aria-label', `Editar ${plan.name} (${plan.preventivePlanCode})`);
        action.addEventListener('click', () => openPlanEditor(plan));
        row.insertCell().append(action);
      }

      table.hidden = data.content.length === 0;
      pagination.hidden = totalPages <= 1;
      message.textContent = totalPages === 0
        ? 'No se encontraron planes preventivos.'
        : `Página ${currentPage + 1} de ${totalPages}.`;
    } catch {
      message.textContent = 'No se ha podido cargar el listado de planes preventivos.';
    } finally {
      setControlsBusy(false);
    }
  }

  openCreatePlan.addEventListener('click', () => {
    createMessage.textContent = '';
    notice.hidden = true;
    createDialog.showModal();
  });

  cancelCreate.addEventListener('click', () => createDialog.close());
  createDialog.addEventListener('cancel', (event) => {
    if (createButton.disabled) {
      event.preventDefault();
    }
  });
  createDialog.addEventListener('close', () => createForm.reset());

  createForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const fields = new FormData(createForm);
    setControlsBusy(true);
    createMessage.textContent = 'Creando plan preventivo…';

    try {
      const { data: plan } = await plansApi.createPreventivePlan({
        createPreventivePlanRequest: planFields(fields),
      });
      createDialog.close();
      notice.textContent = `Plan creado. Código ${plan.preventivePlanCode}.`;
      notice.hidden = false;
      await loadPlans(currentPage);
    } catch (error) {
      createMessage.textContent = await apiErrorMessage(error, 'No se ha podido crear el plan preventivo.');
    } finally {
      setControlsBusy(false);
    }
  });

  function openPlanEditor(plan) {
    if (editButton.disabled) {
      return;
    }

    editingPlanId = plan.id;
    editTitle.textContent = `Editar plan ${plan.preventivePlanCode}`;
    editMessage.textContent = '';
    notice.hidden = true;
    editForm.elements.name.value = plan.name;
    editForm.elements.description.value = plan.description ?? '';
    editForm.elements.active.checked = plan.active;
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
      const { data: plan } = await plansApi.updatePreventivePlan({
        id: editingPlanId,
        updatePreventivePlanRequest: { ...planFields(fields), active: fields.has('active') },
      });
      editDialog.close();
      notice.textContent = `Cambios guardados para ${plan.preventivePlanCode}.`;
      notice.hidden = false;
      await loadPlans(0);
    } catch (error) {
      editMessage.textContent = await apiErrorMessage(error, 'No se ha podido actualizar el plan preventivo.');
    } finally {
      setControlsBusy(false);
    }
  });

  filterType.addEventListener('change', () => {
    for (const field of filterFields) {
      const visible = field.dataset.planFilter === filterType.value;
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
    return loadPlans(0);
  });

  previous.addEventListener('click', () => loadPlans(currentPage - 1));
  next.addEventListener('click', () => loadPlans(currentPage + 1));

  return {
    load() {
      if (!applyFilter.disabled) {
        return loadPlans(currentPage);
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
