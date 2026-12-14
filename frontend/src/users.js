import { apiErrorMessage } from './api/errors';
import { UsuariosApi } from './api/generated';
import { lookupPage } from './api/pagination';
import { personName } from './format';

export function createUserList(configuration, onBusy, onUserUpdated) {
  const usersApi = new UsuariosApi(configuration);
  const usersNotice = document.querySelector('#users-notice');
  const openCreateUser = document.querySelector('#open-create-user');
  const createUserDialog = document.querySelector('#create-user');
  const createUserForm = document.querySelector('#create-user-form');
  const createUserRole = document.querySelector('#create-user-role');
  const createUserButton = createUserForm.querySelector('button[type="submit"]');
  const cancelCreateUser = document.querySelector('#cancel-create-user');
  const createUserMessage = document.querySelector('#create-user-message');
  const editUserDialog = document.querySelector('#edit-user');
  const editUserTitle = document.querySelector('#edit-user-title');
  const editUserForm = document.querySelector('#edit-user-form');
  const editUserRole = document.querySelector('#edit-user-role');
  const editUserButton = editUserForm.querySelector('button[type="submit"]');
  const cancelEditUser = document.querySelector('#cancel-edit-user');
  const editUserMessage = document.querySelector('#edit-user-message');
  const resetPasswordDialog = document.querySelector('#reset-password');
  const resetPasswordUser = document.querySelector('#reset-password-user');
  const resetPasswordForm = document.querySelector('#reset-password-form');
  const resetPasswordButton = resetPasswordForm.querySelector('button[type="submit"]');
  const cancelResetPassword = document.querySelector('#cancel-reset-password');
  const resetPasswordMessage = document.querySelector('#reset-password-message');
  const usersFilters = document.querySelector('#users-filters');
  const filterType = document.querySelector('#users-filter-type');
  const filterRole = document.querySelector('#users-filter-role');
  const filterFields = usersFilters.querySelectorAll('fieldset');
  const applyFilter = usersFilters.querySelector('button[type="submit"]');
  const usersMessage = document.querySelector('#users-message');
  const usersTable = document.querySelector('#users-table');
  const usersRows = document.querySelector('#users-rows');
  const usersPagination = document.querySelector('#users-pagination');
  const previousPage = document.querySelector('#users-previous');
  const nextPage = document.querySelector('#users-next');
  let currentPage = 0;
  let totalPages = 0;
  let activeFilter = { type: 'all', value: '' };
  let editingUserId;
  let passwordResetUser;
  let rolesLoaded = false;

  function userFields(fields) {
    return {
      name: fields.get('name').trim(),
      lastName: fields.get('lastName').trim() || undefined,
      email: fields.get('email').trim(),
      role: fields.get('role'),
    };
  }

  const userQueries = {
    all: (_, page) => usersApi.findAllUsers({ page }),
    email: (email, page) => usersApi.findUsersByEmail({ email, page }),
    enabled: (value, page) => usersApi.findUsersByEnabled({ enabled: value === 'true', page }),
    role: (role, page) => usersApi.findUsersByRole({ role, page }),
    'active-role': (role, page) => usersApi.findActiveUsersByRole({ role, page }),
    code: (userCode) => lookupPage(usersApi.findByUserCode({ userCode })),
    id: (value) => lookupPage(usersApi.findUserById({ id: Number(value) })),
  };

  async function loadRoles() {
    if (rolesLoaded) {
      return;
    }

    const selects = [filterRole, createUserRole, editUserRole];
    try {
      const { data: roles } = await usersApi.listAllRoles();
      for (const select of selects) {
        select.options.length = 1;
        select.options[0].textContent = 'Selecciona un rol';
        for (const role of roles) {
          select.add(new Option(role.description, role.code));
        }
      }
      rolesLoaded = true;
    } catch {
      for (const select of selects) {
        select.options[0].textContent = 'No se han podido cargar los roles';
      }
    }
  }

  function setUserControlsBusy(busy) {
    onBusy(busy);
    applyFilter.disabled = busy;
    openCreateUser.disabled = busy;
    createUserButton.disabled = busy;
    cancelCreateUser.disabled = busy;
    editUserButton.disabled = busy;
    cancelEditUser.disabled = busy;
    resetPasswordButton.disabled = busy;
    cancelResetPassword.disabled = busy;
    previousPage.disabled = busy || currentPage === 0;
    nextPage.disabled = busy || currentPage + 1 >= totalPages;
  }

  function userActionButton(user, label, openDialog) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'btn btn-sm btn-outline-secondary';
    button.textContent = label;
    button.setAttribute('aria-label', `${label}: ${personName(user)} (${user.userCode})`);
    button.addEventListener('click', () => openDialog(user));
    return button;
  }

  async function loadUsers(page) {
    setUserControlsBusy(true);
    usersMessage.textContent = 'Cargando usuarios…';

    try {
      const { data } = await userQueries[activeFilter.type](activeFilter.value, page);
      currentPage = data.page;
      totalPages = data.totalPages;
      usersRows.replaceChildren();

      for (const user of data.content) {
        const row = usersRows.insertRow();
        row.insertCell().textContent = user.userCode;
        row.insertCell().textContent = personName(user);
        row.insertCell().textContent = user.email;
        row.insertCell().textContent = user.role.description;
        row.insertCell().textContent = user.enabled ? 'Habilitado' : 'Deshabilitado';
        const actions = document.createElement('div');
        actions.className = 'form-actions';
        actions.append(
          userActionButton(user, 'Editar', openUserEditor),
          userActionButton(user, 'Restablecer contraseña', openPasswordReset),
        );
        row.insertCell().append(actions);
      }

      usersTable.hidden = data.content.length === 0;
      usersPagination.hidden = totalPages <= 1;
      usersMessage.textContent = totalPages === 0
        ? 'No se encontraron usuarios.'
        : `Página ${currentPage + 1} de ${totalPages}.`;
    } catch {
      usersMessage.textContent = 'No se ha podido cargar el listado de usuarios.';
    } finally {
      setUserControlsBusy(false);
    }
  }

  openCreateUser.addEventListener('click', () => {
    createUserMessage.textContent = '';
    usersNotice.hidden = true;
    createUserDialog.showModal();
  });

  cancelCreateUser.addEventListener('click', () => createUserDialog.close());
  createUserDialog.addEventListener('cancel', (event) => {
    if (createUserButton.disabled) {
      event.preventDefault();
    }
  });
  createUserDialog.addEventListener('close', () => createUserForm.reset());

  createUserForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const fields = new FormData(createUserForm);
    setUserControlsBusy(true);
    createUserMessage.textContent = 'Creando usuario…';

    try {
      const { data: user } = await usersApi.createUser({
        createUserRequest: {
          ...userFields(fields),
          password: fields.get('password'),
        },
      });
      createUserDialog.close();
      usersNotice.textContent = `Usuario creado. Código ${user.userCode}.`;
      usersNotice.hidden = false;
      await loadUsers(currentPage);
    } catch (error) {
      createUserMessage.textContent = await apiErrorMessage(error, 'No se ha podido crear el usuario.');
    } finally {
      setUserControlsBusy(false);
    }
  });

  function openUserEditor(user) {
    if (editUserButton.disabled) {
      return;
    }

    editingUserId = user.id;
    editUserTitle.textContent = `Editar usuario ${user.userCode}`;
    editUserMessage.textContent = '';
    usersNotice.hidden = true;
    editUserForm.elements.name.value = user.name;
    editUserForm.elements.lastName.value = user.lastName ?? '';
    editUserForm.elements.email.value = user.email;
    editUserRole.value = user.role.code;
    editUserForm.elements.enabled.checked = user.enabled;
    editUserDialog.showModal();
  }

  cancelEditUser.addEventListener('click', () => editUserDialog.close());
  editUserDialog.addEventListener('cancel', (event) => {
    if (editUserButton.disabled) {
      event.preventDefault();
    }
  });

  editUserForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const fields = new FormData(editUserForm);
    setUserControlsBusy(true);
    editUserMessage.textContent = 'Guardando cambios…';

    try {
      const { data: user } = await usersApi.updateUser({
        id: editingUserId,
        updateUserRequest: { ...userFields(fields), enabled: fields.has('enabled') },
      });
      editUserDialog.close();

      if (onUserUpdated(user) === false) {
        return;
      }

      usersNotice.textContent = `Cambios guardados para ${user.userCode}.`;
      usersNotice.hidden = false;
      await loadUsers(0);
    } catch (error) {
      editUserMessage.textContent = await apiErrorMessage(error, 'No se ha podido actualizar el usuario.');
    } finally {
      setUserControlsBusy(false);
    }
  });

  function openPasswordReset(user) {
    if (resetPasswordButton.disabled) {
      return;
    }

    passwordResetUser = user;
    resetPasswordUser.textContent = `${personName(user)} (${user.userCode})`;
    resetPasswordMessage.textContent = '';
    usersNotice.hidden = true;
    resetPasswordDialog.showModal();
  }

  cancelResetPassword.addEventListener('click', () => resetPasswordDialog.close());
  resetPasswordDialog.addEventListener('cancel', (event) => {
    if (resetPasswordButton.disabled) {
      event.preventDefault();
    }
  });
  resetPasswordDialog.addEventListener('close', () => resetPasswordForm.reset());

  resetPasswordForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const fields = new FormData(resetPasswordForm);
    const password = fields.get('password');
    if (password !== fields.get('confirmation')) {
      resetPasswordMessage.textContent = 'Las contraseñas no coinciden.';
      return;
    }

    setUserControlsBusy(true);
    resetPasswordMessage.textContent = 'Restableciendo contraseña…';
    try {
      await usersApi.resetUserPassword({
        id: passwordResetUser.id,
        resetUserPasswordRequest: { password },
      });
      resetPasswordDialog.close();
      usersNotice.textContent = `Contraseña restablecida para ${passwordResetUser.userCode}.`;
      usersNotice.hidden = false;
    } catch (error) {
      resetPasswordMessage.textContent = await apiErrorMessage(error, 'No se ha podido restablecer la contraseña.');
    } finally {
      setUserControlsBusy(false);
    }
  });

  filterType.addEventListener('change', () => {
    for (const field of filterFields) {
      const visible = field.dataset.userFilters.split(' ').includes(filterType.value);
      field.hidden = !visible;
      field.disabled = !visible;
    }
  });

  usersFilters.addEventListener('submit', (event) => {
    event.preventDefault();
    const fields = new FormData(usersFilters);
    const type = fields.get('type');
    const value = fields.get('value')?.trim() ?? '';
    if (type !== 'all' && value === '') {
      usersMessage.textContent = 'Introduce un valor para la búsqueda.';
      return;
    }

    activeFilter = { type, value };
    currentPage = 0;
    totalPages = 0;
    usersTable.hidden = true;
    usersPagination.hidden = true;
    return loadUsers(0);
  });

  previousPage.addEventListener('click', () => loadUsers(currentPage - 1));
  nextPage.addEventListener('click', () => loadUsers(currentPage + 1));

  return {
    load() {
      return Promise.all([loadUsers(currentPage), loadRoles()]);
    },
    reset() {
      activeFilter = { type: 'all', value: '' };
      currentPage = 0;
      totalPages = 0;
      usersFilters.reset();
      filterType.dispatchEvent(new Event('change'));
      usersRows.replaceChildren();
      usersTable.hidden = true;
      usersPagination.hidden = true;
      usersNotice.hidden = true;
      usersMessage.textContent = '';
      for (const dialog of [createUserDialog, editUserDialog, resetPasswordDialog]) {
        if (dialog.open) {
          dialog.close();
        }
      }
      createUserForm.reset();
      editUserForm.reset();
      resetPasswordForm.reset();
      editingUserId = undefined;
      passwordResetUser = undefined;
      rolesLoaded = false;
    },
  };
}
