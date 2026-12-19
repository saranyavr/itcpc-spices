import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { LivePriceService } from '../core/live.price';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, DatePipe],
  template: `
    <div class="shell">
      <aside class="sidebar" [class.open]="open()">
        <div class="brand">
          <div class="brand-logo"><span class="ms">eco</span></div>
          <div><b>ITCPC Spices</b><small>Cardamom Trade Platform</small></div>
        </div>
        <div class="nav-label">Menu</div>
        <nav class="nav">
          @for (n of visibleNav; track n.path) {
            <a [routerLink]="n.path" routerLinkActive="active" (click)="open.set(false)">
              <span class="ms">{{ n.icon }}</span>{{ n.label }}
            </a>
          }
        </nav>
        <div class="sidebar-foot-wrap">
          @if (menu()) {
            <div class="user-menu">
              <a routerLink="/profile" (click)="menu.set(false); open.set(false)"><span class="ms">person</span>Profile</a>
              <button type="button" (click)="logout()"><span class="ms">logout</span>Logout</button>
            </div>
          }
          <div class="sidebar-foot" style="cursor:pointer" (click)="menu.set(!menu())">
            <div class="avatar">{{ initial }}</div>
            <div class="who"><b>{{ auth.email || 'User' }}</b><small>{{ auth.role }}</small></div>
            <span class="ms">expand_less</span>
          </div>
        </div>
      </aside>
      <div class="scrim" [class.show]="open()" (click)="open.set(false)"></div>

      <div class="main">
        <header class="topbar">
          <button class="icon-btn menu-btn" (click)="open.set(!open())"><span class="ms">menu</span></button>
          <span class="topbar-title">{{ today | date: 'EEEE, d MMMM y' }}</span>
          <div class="topbar-right">
            <a routerLink="/notifications" class="icon-btn" title="Alerts"><span class="ms">notifications</span></a>
            <span class="role-chip">{{ auth.role }}</span>
          </div>
        </header>
        <router-outlet />
      </div>
    </div>

    <div class="toasts">
      @for (t of toast.toasts(); track t.id) {
        <div class="toast" [class.err]="t.kind === 'err'">
          <span class="ms">{{ t.kind === 'ok' ? 'check_circle' : 'error' }}</span>{{ t.text }}
        </div>
      }
    </div>
  `,
})
export class Shell {
  auth = inject(AuthService);
  toast = inject(ToastService);
  private router = inject(Router);
  private live = inject(LivePriceService);

  open = signal(false);
  menu = signal(false);
  today = new Date();
  initial = (this.auth.email || 'U').charAt(0).toUpperCase();

  nav: { path: string; icon: string; label: string; adminOnly?: boolean; roles?: string[]; sellerOnly?: boolean }[] = [
    { path: '/dashboard', icon: 'dashboard', label: 'Dashboard' },
    { path: '/pricing', icon: 'sell', label: 'Market Prices' },
    { path: '/users', icon: 'group', label: 'Users', adminOnly: true },
    { path: '/auctions', icon: 'gavel', label: 'Auctions' },
    { path: '/inventory', icon: 'inventory_2', label: 'Inventory' },
    { path: '/billing', icon: 'receipt_long', label: 'Billing' },
    { path: '/wallet', icon: 'account_balance_wallet', label: 'Wallet', sellerOnly: true },
    { path: '/reports', icon: 'analytics', label: 'Reports' },
    { path: '/notifications', icon: 'notifications', label: 'Alerts' },
  ];

  constructor() {
    this.live.connect();
  }

  get visibleNav() {
    return this.nav.filter(
      (n) => (!n.adminOnly || this.auth.role === 'ADMIN') && (!n.roles || n.roles.includes(this.auth.role ?? '')) &&
        (!n.sellerOnly || this.auth.isSeller),
    );
  }

  logout() {
    this.live.disconnect();
    this.auth.logout();
    this.router.navigateByUrl('/login');
  }
}