import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: 'login', loadComponent: () => import('./features/auth/login/login.component').then((m) => m.LoginComponent) },
  {
    path: '',
    loadComponent: () => import('./core/layouts/app-layout/app-layout.component').then((m) => m.AppLayoutComponent),
    children: [
      { path: 'dashboard', loadComponent: () => import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent) },
      { path: 'crises', loadChildren: () => import('./features/crises/routes/crises.routes').then((m) => m.CRISE_ROUTES) },
      { path: 'usuarios', loadChildren: () => import('./features/usuarios/routes/usuarios.routes').then((m) => m.USUARIOS_ROUTES) },
      { path: 'perfis', loadChildren: () => import('./features/perfis/routes/perfis.routes').then((m) => m.PERFIS_ROUTES) },
      { path: 'auditorias', loadChildren: () => import('./features/auditorias/routes/auditorias.routes').then((m) => m.AUDITORIAS_ROUTES) }
    ]
  }
];
