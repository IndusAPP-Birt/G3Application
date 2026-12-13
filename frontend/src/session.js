import { apiErrorMessage } from './api/errors';
import { AutenticacinApi, Configuration, ResponseError, UsuariosApi } from './api/generated';
import { personName } from './format';

export function createSession({ onHideViews, onResetViews, onActivateAccount, onBusyChange }) {
  let accessToken = '';
  const configuration = new Configuration({
    basePath: '',
    accessToken: () => accessToken,
  });
  const authApi = new AutenticacinApi(configuration);
  const accounts = new Map();
  const busyActivities = new Set();
  const accountControls = document.querySelector('#account-controls');
  const accountSelect = document.querySelector('#active-account');
  const addAccount = document.querySelector('#add-account');
  const signOut = document.querySelector('#sign-out');
  const form = document.querySelector('#login-form');
  const submitButton = form.querySelector('button[type="submit"]');
  const cancelLogin = document.querySelector('#cancel-login');
  const message = document.querySelector('#login-message');
  const profile = document.querySelector('#user-profile');
  const userName = document.querySelector('#user-name');
  const userRole = document.querySelector('#user-role');

  let signedInUser;
  let expiryTimer;

  function showProfile(user) {
    signedInUser = user;
    const account = accounts.get(user.id);
    account.user = user;
    userName.textContent = personName(user);
    userRole.textContent = user.role.description;
    renderAccounts();
  }

  function updateActiveProfile(user) {
    if (user.id !== signedInUser?.id) {
      return;
    }
    if (user.email !== signedInUser.email) {
      discardAccount(user.id);
      promptLogin('Correo actualizado. Vuelve a iniciar sesión con el nuevo correo.', user.email);
      return false;
    }
    showProfile(user);
  }

  function hideAccountViews() {
    profile.hidden = true;
    onHideViews();
  }

  function resetAccountViews() {
    hideAccountViews();
    userName.textContent = '';
    userRole.textContent = '';
    onResetViews();
  }

  function promptLogin(text, email = '') {
    hideAccountViews();
    form.reset();
    form.elements.email.value = email;
    form.hidden = false;
    message.textContent = text;
    renderAccounts();
    form.elements.email.focus();
  }

  function discardAccount(id) {
    accounts.delete(id);
    if (signedInUser?.id === id) {
      clearTimeout(expiryTimer);
      signedInUser = undefined;
      accessToken = '';
      resetAccountViews();
    }
  }

  function updateAccountControls() {
    const busy = busyActivities.size > 0;
    const active = accounts.get(signedInUser?.id);
    if (!busy && active && active.expiresAt <= Date.now()) {
      discardAccount(active.user.id);
      promptLogin('La sesión ha caducado. Vuelve a iniciar sesión.', active.user.email);
      return;
    }

    accountSelect.disabled = busy;
    addAccount.disabled = busy || !form.hidden;
    signOut.disabled = busy;
    submitButton.disabled = busy;
    cancelLogin.disabled = busy;
    onBusyChange(busy);
  }

  function setActivity(activity, busy) {
    if (busy) {
      busyActivities.add(activity);
    } else {
      busyActivities.delete(activity);
    }
    updateAccountControls();
  }

  function renderAccounts() {
    const options = [new Option('Selecciona una cuenta', '')];
    for (const { user } of accounts.values()) {
      options.push(new Option(`${personName(user)} · ${user.role.description} (${user.email})`, String(user.id)));
    }
    accountSelect.replaceChildren(...options);
    accountSelect.value = signedInUser ? String(signedInUser.id) : '';
    accountControls.hidden = accounts.size === 0;
    signOut.hidden = !signedInUser;
    cancelLogin.hidden = !signedInUser;
    updateAccountControls();
  }

  async function loadAccountProfile(token) {
    const accountApi = new UsuariosApi(new Configuration({ basePath: '', accessToken: token }));
    const { data: user } = await accountApi.getAuthenticatedUser();
    return user;
  }

  async function activateAccount(account) {
    clearTimeout(expiryTimer);
    resetAccountViews();
    accessToken = account.token;
    accounts.set(account.user.id, account);
    form.reset();
    form.hidden = true;
    profile.hidden = false;
    message.textContent = '';
    showProfile(account.user);
    expiryTimer = setTimeout(updateAccountControls, Math.max(0, account.expiresAt - Date.now()));

    await onActivateAccount(account.user.role.code);
  }

  async function switchAccount(id) {
    const account = accounts.get(id);
    if (!account || busyActivities.size > 0) {
      renderAccounts();
      return;
    }
    if (account.expiresAt <= Date.now()) {
      discardAccount(id);
      promptLogin('La sesión ha caducado. Vuelve a iniciar sesión.', account.user.email);
      return;
    }

    setActivity('session', true);
    hideAccountViews();
    try {
      const user = await loadAccountProfile(account.token);
      if (user.id !== id) {
        discardAccount(id);
        promptLogin('La cuenta ya no está disponible con esta sesión. Vuelve a iniciar sesión.', account.user.email);
        return;
      }
      await activateAccount({ ...account, user });
    } catch (error) {
      if (error instanceof ResponseError && [401, 404].includes(error.response.status)) {
        discardAccount(id);
        promptLogin('La cuenta ya no está disponible con esta sesión. Vuelve a iniciar sesión.', account.user.email);
      } else {
        promptLogin('No se ha podido cargar esa cuenta. Puedes volver a seleccionarla.', account.user.email);
      }
    } finally {
      setActivity('session', false);
    }
  }

  accountSelect.addEventListener('change', () => switchAccount(Number(accountSelect.value)));
  addAccount.addEventListener('click', () => promptLogin('Inicia sesión con la cuenta que quieres añadir.'));
  cancelLogin.addEventListener('click', () => switchAccount(signedInUser?.id));
  signOut.addEventListener('click', () => {
    discardAccount(signedInUser?.id);
    promptLogin('Sesión cerrada.');
  });

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (busyActivities.size > 0) {
      return;
    }

    const fields = new FormData(form);
    setActivity('session', true);
    message.textContent = 'Iniciando sesión…';
    let token;

    try {
      const login = await authApi.login({
        loginRequest: {
          email: fields.get('email'),
          password: fields.get('password'),
        },
      });
      token = login.data?.accessToken;
      if (!token) {
        throw new Error('La respuesta de inicio de sesión no incluye el token.');
      }

      const expiresAt = Date.now() + login.data.expiresIn * 1000;
      form.elements.password.value = '';
      const user = await loadAccountProfile(token);
      await activateAccount({ user, token, expiresAt });
    } catch (error) {
      const fallback = token
        ? 'No se ha podido cargar el perfil. Vuelve a iniciar sesión.'
        : 'No se ha podido iniciar sesión.';
      message.textContent = await apiErrorMessage(error, fallback);
    } finally {
      setActivity('session', false);
    }
  });

  return {
    configuration,
    getUser: () => signedInUser,
    isBusy: () => busyActivities.size > 0,
    setActivity,
    updateActiveProfile,
  };
}
