import './style.css';
import { createSession } from './session';
import { createWorkspace } from './workspace';

const session = createSession({
  onHideViews: () => workspace.hide(),
  onResetViews: () => workspace.reset(),
  onActivateAccount: (role) => workspace.open(role),
  onBusyChange: (busy) => workspace.setNavigationBusy(busy),
});
const workspace = createWorkspace(session);
