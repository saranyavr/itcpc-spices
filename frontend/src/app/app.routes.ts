import { Routes } from '@angular/router';
import { authGuard, adminGuard, ownerGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: 'forgot-password',
    loadComponent: () => import('./features/auth/forgot-password/forgot-password').then((m) => m.ForgotPassword),
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register').then((m) => m.Register),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell').then((m) => m.Shell),
    children: [
      { path: 'dashboard', loadComponent: () => import('./features/dashboard/dashboard').then((m) => m.Dashboard) },
      { path: 'pricing', loadComponent: () => import('./features/pricing/pricing').then((m) => m.Pricing) },
      { path: 'auctions', loadComponent: () => import('./features/auction/auctions').then((m) => m.Auctions) },
      { path: 'inventory', loadComponent: () => import('./features/inventory/inventory').then((m) => m.Inventory) },
      { path: 'billing', loadComponent: () => import('./features/billing/billing').then((m) => m.Billing) },
      { path: 'reports', loadComponent: () => import('./features/reporting/reporting').then((m) => m.Reporting) },
      { path: 'notifications', loadComponent: () => import('./features/notifications/notificatons').then((m) => m.Notifications) },
      { path: 'profile', loadComponent: () => import('./features/profile/profile').then((m) => m.Profile) },
      { path: 'wallet', canActivate: [ownerGuard], loadComponent: () => import('./features/wallet/wallet').then((m) => m.MyWallet) },
      { path: 'users', canActivate: [adminGuard], loadComponent: () => import('./features/users/users').then((m) => m.Users) },
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
    ],
  },
  { path: '**', redirectTo: '' },
];