import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: 'pricing',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/pricing/price-list/price-list').then((m) => m.PriceList),
  },
  { path: '', pathMatch: 'full', redirectTo: 'pricing' },
  { path: '**', redirectTo: 'pricing' },
];