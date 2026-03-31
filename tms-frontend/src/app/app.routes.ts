import { Routes } from '@angular/router';
import { roleGuard } from './core/role.guard';

// Auth pages (standalone components)
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register/register.component';

// Route guards
import { AuthGuard } from './core/auth-guard';
import { GuestGuard } from './core/guest-guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent, canActivate: [GuestGuard] },
  { path: 'register', component: RegisterComponent, canActivate: [GuestGuard] },

  /**
   * ADMIN AREA (with shell + navbar)
   * - /admin                -> Admin Dashboard (default)
   * - /admin/teams          -> Teams list
   * - /admin/teams/new      -> Create team
   * - /admin/teams/:id      -> Team detail
   * - /admin/settings       -> Admin settings (stub)
   */
  {
    path: 'admin',
    loadComponent: () =>
      import('./admin/admin-shell.component').then(m => m.AdminShellComponent),
    canActivate: [roleGuard],
    data: { roles: ['ADMIN'] },
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./admin/admin-dashboard.component').then(m => m.AdminDashboardComponent),
      },
      {
        path: 'teams',
        loadComponent: () =>
          import('./admin/teams/teams-list.component').then(m => m.TeamsListComponent),
      },
      {
        path: 'teams/new',
        loadComponent: () =>
          import('./admin/team-create.component').then(m => m.TeamCreateComponent),
      },
      {
        path: 'teams/:id',
        loadComponent: () =>
          import('./admin/teams/team-detail.component').then(m => m.TeamDetailComponent),
      },
      {
        path: 'settings',
        loadComponent: () =>
          import('./admin/settings/admin-settings.component').then(m => m.AdminSettingsComponent),
      },
    ],
  },

  // Tasks area
  {
    path: 'tasks/new',
    loadComponent: () =>
      import('./tasks/create-task/create-task.component').then(m => m.CreateTaskComponent),
    canActivate: [AuthGuard],
  },
  {
    path: 'tasks/:id/edit',
    loadComponent: () =>
      import('./tasks/edit-task/edit-task.component').then(m => m.EditTaskComponent),
    canActivate: [AuthGuard],
  },
  {
    path: 'dashboard',
    loadComponent: () =>
      import('./tasks/dashboard/dashboard.component').then(m => m.DashboardComponent),
    canActivate: [AuthGuard],
  },
  {
  path: 'settings',
  loadComponent: () =>
    import('./settings/settings-shell/settings.component').then(m => m.SettingsComponent),
  canActivate: [AuthGuard],
},

  // Misc
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  {
    path: 'due-alerts',
    loadComponent: () =>
      import('./tasks/due-date-alerts/due-date-alerts.component').then(
        m => m.DueDateAlertsComponent
      ),
    canActivate: [AuthGuard],
  },
  {
    path: '**',
    loadComponent: () =>
      import('./stub-404/stub-404.component').then(m => m.Stub404Component),
  },
];