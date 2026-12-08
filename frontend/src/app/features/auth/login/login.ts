import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <div style="max-width: 320px; margin: 80px auto; display: grid; gap: 12px;">
      <h2>ITCPC Spices</h2>
      <input [(ngModel)]="identifier" placeholder="Email / username / phone" />
      <input [(ngModel)]="password" type="password" placeholder="Password" />
      <button (click)="submit()">Login</button>
      @if (error) {
        <p style="color: red">{{ error }}</p>
      }
    </div>
  `,
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);

  identifier = '';
  password = '';
  error = '';

  submit() {
    this.error = '';
    this.auth.login(this.identifier, this.password).subscribe({
      next: () => this.router.navigateByUrl('/pricing'),
      error: () => (this.error = 'Invalid credentials'),
    });
  }
}