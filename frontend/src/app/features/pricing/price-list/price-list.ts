import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/auth.service';

@Component({
  selector: 'app-price-list',
  template: `
    <h2>Prices</h2>
    <p>Logged in as {{ auth.role }}</p>
    <button (click)="logout()">Logout</button>
  `,
})
export class PriceList {
  auth = inject(AuthService);
  private router = inject(Router);

  logout() {
    this.auth.logout();
    this.router.navigateByUrl('/login');
  }
}