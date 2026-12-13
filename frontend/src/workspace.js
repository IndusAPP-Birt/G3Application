import { createIncidentTechnicianAssignment } from './incident-dialogs';
import { createMachineList } from './machines';
import {
  createAdminIncidentList, createAssignedIncidentList, createManagedIncidentList, createReportedIncidentList,
} from './managed-incidents';
import { createPreventiveAssignmentList } from './preventive-assignments';
import { createPreventiveIncidentList } from './preventive-incidents';
import { createPreventivePlanList } from './preventive-plans';
import { createMyPreventiveList, createPreventiveList } from './preventives';
import { createUserList } from './users';

import adminIncidentsMarkup from './views/admin-incidents.html?raw';
import assignedIncidentsMarkup from './views/assigned-incidents.html?raw';
import incidentDialogsMarkup from './views/incident-dialogs.html?raw';
import inspectorIncidentsMarkup from './views/inspector-incidents.html?raw';
import machinesMarkup from './views/machines.html?raw';
import myPreventivesMarkup from './views/my-preventives.html?raw';
import preventiveAssignmentsMarkup from './views/preventive-assignments.html?raw';
import preventivePlansMarkup from './views/preventive-plans.html?raw';
import preventivesMarkup from './views/preventives.html?raw';
import usersMarkup from './views/users.html?raw';

function mountWorkspace() {
  document.querySelector('#inspector-workspace').innerHTML = myPreventivesMarkup + inspectorIncidentsMarkup;
  document.querySelector('#technician-workspace').innerHTML = assignedIncidentsMarkup;
  document.querySelector('#administration-workspace').innerHTML = [
    usersMarkup, machinesMarkup, preventivePlansMarkup, preventiveAssignmentsMarkup,
    preventivesMarkup, adminIncidentsMarkup,
  ].join('\n');
  document.querySelector('#workspace-dialogs').innerHTML = incidentDialogsMarkup;
}

function createNavigation(selector, defaultView, modules, onNavigate) {
  const navigation = document.querySelector(selector);
  const views = Object.entries(modules).map(([id, view]) => {
    const button = document.querySelector(`#show-${id}`);
    const section = document.querySelector(`#${id}`);
    button.addEventListener('click', () => onNavigate(() => show(id)));
    return { id, view, button, section };
  });

  function select(activeId) {
    for (const { id, button, section } of views) {
      section.hidden = id !== activeId;
      button.setAttribute('aria-pressed', String(id === activeId));
    }
  }

  function show(id) {
    navigation.hidden = false;
    select(id);
    return modules[id].load();
  }

  return {
    open: () => show(defaultView),
    hide() {
      navigation.hidden = true;
      select();
    },
    reset() {
      for (const { view } of views) {
        view.reset();
      }
    },
    setBusy(busy) {
      for (const { button } of views) {
        button.disabled = busy;
      }
    },
  };
}

export function createWorkspace({ configuration, getUser, isBusy, setActivity, updateActiveProfile }) {
  mountWorkspace();
  const activity = (view) => (busy) => setActivity(view, busy);
  const technicianAssignment = createIncidentTechnicianAssignment(configuration, activity('technician-assignment'), getUser);
  const linkedIncidents = createPreventiveIncidentList(configuration, activity('preventive-incidents'), getUser, technicianAssignment);
  const assignedIncidentsSection = document.querySelector('#assigned-incidents');
  const assignedIncidents = createAssignedIncidentList(configuration, activity('assigned-incidents'), linkedIncidents, getUser);

  async function navigate(role, show) {
    if (getUser()?.role.code !== role || isBusy()) {
      return;
    }
    setActivity('navigation', true);
    try {
      await show();
    } finally {
      setActivity('navigation', false);
    }
  }

  const inspector = createNavigation('#inspector-views', 'my-preventives', {
    'my-preventives': createMyPreventiveList(configuration, activity('my-preventives'), linkedIncidents.open),
    'managed-incidents': createManagedIncidentList(
      configuration, activity('managed-incidents'), linkedIncidents, technicianAssignment, getUser,
    ),
    'reported-incidents': createReportedIncidentList(
      configuration, activity('reported-incidents'), linkedIncidents, technicianAssignment,
    ),
  }, (show) => navigate('ROLE_INSPECTOR', show));

  const administration = createNavigation('#administration', 'users', {
    users: createUserList(configuration, activity('users'), updateActiveProfile),
    machines: createMachineList(configuration, activity('machines')),
    plans: createPreventivePlanList(configuration, activity('plans')),
    assignments: createPreventiveAssignmentList(configuration, activity('assignments')),
    preventives: createPreventiveList(configuration, activity('preventives'), linkedIncidents.open),
    incidents: createAdminIncidentList(configuration, activity('incidents'), linkedIncidents),
  }, (show) => navigate('ROLE_ADMINISTRATOR', show));

  return {
    open(role) {
      switch (role) {
        case 'ROLE_ADMINISTRATOR':
          return administration.open();
        case 'ROLE_INSPECTOR':
          return inspector.open();
        case 'ROLE_MAINTENANCE_TECHNICIAN':
          assignedIncidentsSection.hidden = false;
          return assignedIncidents.load();
      }
    },
    hide() {
      inspector.hide();
      administration.hide();
      assignedIncidentsSection.hidden = true;
    },
    reset() {
      technicianAssignment.reset();
      linkedIncidents.reset();
      assignedIncidents.reset();
      inspector.reset();
      administration.reset();
    },
    setNavigationBusy(busy) {
      inspector.setBusy(busy);
      administration.setBusy(busy);
    },
  };
}
