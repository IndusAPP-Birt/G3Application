import { apiErrorMessage } from './api/errors';
import { MquinasApi, parseDate, serializeDate } from './api/generated';
import { lookupPage } from './api/pagination';

function machineFields(fields) {
  return {
    name: fields.get('name').trim(),
    manufacturer: fields.get('manufacturer').trim() || undefined,
    model: fields.get('model').trim() || undefined,
    serialNumber: fields.get('serialNumber').trim() || undefined,
    location: fields.get('location').trim() || undefined,
  };
}

export function createMachineList(configuration, onBusy) {
  const machinesApi = new MquinasApi(configuration);
  const openCreateMachine = document.querySelector('#open-create-machine');
  const createDialog = document.querySelector('#create-machine');
  const createForm = document.querySelector('#create-machine-form');
  const createButton = createForm.querySelector('button[type="submit"]');
  const cancelCreate = document.querySelector('#cancel-create-machine');
  const createMessage = document.querySelector('#create-machine-message');
  const editDialog = document.querySelector('#edit-machine');
  const editForm = document.querySelector('#edit-machine-form');
  const editAssetCode = document.querySelector('#edit-machine-asset-code');
  const editCommissionedAt = document.querySelector('#edit-machine-commissioned-at');
  const editStatus = document.querySelector('#edit-machine-status');
  const editButton = editForm.querySelector('button[type="submit"]');
  const cancelEdit = document.querySelector('#cancel-edit-machine');
  const editMessage = document.querySelector('#edit-machine-message');
  const assetCodeDialog = document.querySelector('#change-asset-code');
  const assetCodeMachine = document.querySelector('#change-asset-code-machine');
  const assetCodeForm = document.querySelector('#change-asset-code-form');
  const saveAssetCode = assetCodeForm.querySelector('button[type="submit"]');
  const cancelAssetCode = document.querySelector('#cancel-change-asset-code');
  const assetCodeMessage = document.querySelector('#change-asset-code-message');
  const notice = document.querySelector('#machines-notice');
  const filters = document.querySelector('#machines-filters');
  const filterType = document.querySelector('#machines-filter-type');
  const filterStatus = document.querySelector('#machines-filter-status');
  const filterFields = filters.querySelectorAll('fieldset');
  const applyFilter = filters.querySelector('button[type="submit"]');
  const message = document.querySelector('#machines-message');
  const table = document.querySelector('#machines-table');
  const rows = document.querySelector('#machines-rows');
  const pagination = document.querySelector('#machines-pagination');
  const previous = document.querySelector('#machines-previous');
  const next = document.querySelector('#machines-next');
  let currentPage = 0;
  let totalPages = 0;
  let activeFilter = { type: 'all', value: '' };
  let statusesRequested = false;
  let editingMachine;
  let machineForCodeChange;

  const queries = {
    all: (_, page) => machinesApi.findAllMachines({ page }),
    'asset-code': (assetCode, page) => machinesApi.findMachinesByAssetCode({ assetCode, page }),
    'serial-number': (serialNumber, page) => machinesApi.findMachinesBySerialNumber({ serialNumber, page }),
    status: (status, page) => machinesApi.findMachinesByStatus({ status, page }),
    id: (id) => lookupPage(machinesApi.findMachineById({ id: Number(id) })),
  };

  async function loadStatuses() {
    if (statusesRequested) {
      return;
    }

    statusesRequested = true;
    try {
      const { data: statuses } = await machinesApi.listAllStatuses();
      for (const select of [filterStatus, editStatus]) {
        select.options[0].textContent = 'Selecciona un estado';
        for (const status of statuses) {
          select.add(new Option(status.description, status.code));
        }
      }
      if (editDialog.open && !editStatus.value) {
        editStatus.value = editingMachine.status.code;
      }
    } catch {
      statusesRequested = false;
      filterStatus.options[0].textContent = 'No se han podido cargar los estados';
      editStatus.options[0].textContent = 'No se han podido cargar los estados';
    }
  }

  function setControlsBusy(busy) {
    onBusy(busy);
    openCreateMachine.disabled = busy;
    createButton.disabled = busy;
    cancelCreate.disabled = busy;
    editButton.disabled = busy;
    cancelEdit.disabled = busy;
    saveAssetCode.disabled = busy;
    cancelAssetCode.disabled = busy;
    applyFilter.disabled = busy;
    previous.disabled = busy || currentPage === 0;
    next.disabled = busy || currentPage + 1 >= totalPages;
  }

  function machineActionButton(machine, label, openDialog) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'btn btn-sm btn-outline-secondary';
    button.textContent = label;
    button.setAttribute('aria-label', `${label}: ${machine.name} (${machine.assetCode})`);
    button.addEventListener('click', () => openDialog(machine));
    return button;
  }

  async function loadMachines(page) {
    setControlsBusy(true);
    message.textContent = 'Cargando máquinas…';

    try {
      const { data } = await queries[activeFilter.type](activeFilter.value, page);
      currentPage = data.page;
      totalPages = data.totalPages;
      rows.replaceChildren();

      for (const machine of data.content) {
        const row = rows.insertRow();
        row.insertCell().textContent = machine.assetCode;
        row.insertCell().textContent = machine.name;
        row.insertCell().textContent = machine.serialNumber ?? '—';
        row.insertCell().textContent = machine.location ?? '—';
        row.insertCell().textContent = machine.status.description;
        const actions = document.createElement('div');
        actions.className = 'form-actions';
        actions.append(
          machineActionButton(machine, 'Editar', openMachineEditor),
          machineActionButton(machine, 'Corregir código patrimonial', openAssetCodeEditor),
        );
        row.insertCell().append(actions);
      }

      table.hidden = data.content.length === 0;
      pagination.hidden = totalPages <= 1;
      message.textContent = totalPages === 0
        ? 'No se encontraron máquinas.'
        : `Página ${currentPage + 1} de ${totalPages}.`;
    } catch {
      message.textContent = 'No se ha podido cargar el listado de máquinas.';
    } finally {
      setControlsBusy(false);
    }
  }

  openCreateMachine.addEventListener('click', () => {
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
    createMessage.textContent = 'Creando máquina…';

    try {
      const { data: machine } = await machinesApi.createMachine({
        createMachineRequest: {
          assetCode: fields.get('assetCode').trim(),
          ...machineFields(fields),
          commissionedAt: parseDate(fields.get('commissionedAt')),
        },
      });
      createDialog.close();
      notice.textContent = `Máquina creada. Código patrimonial ${machine.assetCode}.`;
      notice.hidden = false;
      await loadMachines(currentPage);
    } catch (error) {
      createMessage.textContent = await apiErrorMessage(error, 'No se ha podido crear la máquina.');
    } finally {
      setControlsBusy(false);
    }
  });

  function openMachineEditor(machine) {
    if (editButton.disabled) {
      return;
    }

    editingMachine = machine;
    editAssetCode.textContent = machine.assetCode;
    editCommissionedAt.textContent = machine.commissionedAt ? serializeDate(machine.commissionedAt) : '—';
    editMessage.textContent = '';
    notice.hidden = true;
    editForm.elements.name.value = machine.name;
    editForm.elements.manufacturer.value = machine.manufacturer ?? '';
    editForm.elements.model.value = machine.model ?? '';
    editForm.elements.serialNumber.value = machine.serialNumber ?? '';
    editForm.elements.location.value = machine.location ?? '';
    editStatus.value = machine.status.code;
    editDialog.showModal();
    void loadStatuses();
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
      const { data: machine } = await machinesApi.updateMachine({
        id: editingMachine.id,
        updateMachineRequest: { ...machineFields(fields), status: fields.get('status') },
      });
      editDialog.close();
      notice.textContent = `Cambios guardados para ${machine.assetCode}.`;
      notice.hidden = false;
      await loadMachines(0);
    } catch (error) {
      editMessage.textContent = await apiErrorMessage(error, 'No se ha podido actualizar la máquina.');
    } finally {
      setControlsBusy(false);
    }
  });

  function openAssetCodeEditor(machine) {
    if (saveAssetCode.disabled) {
      return;
    }

    machineForCodeChange = machine;
    assetCodeMachine.textContent = `${machine.name} (${machine.assetCode})`;
    assetCodeMessage.textContent = '';
    notice.hidden = true;
    assetCodeDialog.showModal();
  }

  cancelAssetCode.addEventListener('click', () => assetCodeDialog.close());
  assetCodeDialog.addEventListener('cancel', (event) => {
    if (saveAssetCode.disabled) {
      event.preventDefault();
    }
  });
  assetCodeDialog.addEventListener('close', () => assetCodeForm.reset());

  assetCodeForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const fields = new FormData(assetCodeForm);
    setControlsBusy(true);
    assetCodeMessage.textContent = 'Guardando código patrimonial…';

    try {
      const { data: machine } = await machinesApi.updateMachineAssetCode({
        id: machineForCodeChange.id,
        updateAssetCodeRequest: { assetCode: fields.get('assetCode').trim() },
      });
      assetCodeDialog.close();
      notice.textContent = `Código patrimonial actualizado a ${machine.assetCode}.`;
      notice.hidden = false;
      await loadMachines(0);
    } catch (error) {
      assetCodeMessage.textContent = await apiErrorMessage(error, 'No se ha podido corregir el código patrimonial.');
    } finally {
      setControlsBusy(false);
    }
  });

  filterType.addEventListener('change', () => {
    for (const field of filterFields) {
      const visible = field.dataset.machineFilter === filterType.value;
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
    return loadMachines(0);
  });

  previous.addEventListener('click', () => loadMachines(currentPage - 1));
  next.addEventListener('click', () => loadMachines(currentPage + 1));

  return {
    load() {
      if (!applyFilter.disabled) {
        return Promise.all([loadMachines(currentPage), loadStatuses()]);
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
