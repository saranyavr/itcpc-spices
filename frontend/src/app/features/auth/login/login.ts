import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="auth">
      <section class="auth-hero">
        <div class="brand">
          <div class="brand-logo"><span class="ms">eco</span></div>
          <div><b>ITCPC Spices</b><small>Cardamom Trade Platform</small></div>
        </div>
        <div>
          <h1>Trade cardamom with clarity.</h1>
          <p>Daily prices, live auctions, stock and billing, all in one place.</p>
        </div>
        <div class="auth-points">
          <div><span class="ms">sell</span>Open and close prices, every day</div>
          <div><span class="ms">gavel</span>Transparent auctions and bids</div>
          <div><span class="ms">receipt_long</span>Instant billing and reports</div>
        </div>
      </section>

      <section class="auth-panel">
        <div class="auth-card">
          <div>
            <h2>Welcome back</h2>
            <p class="muted">Sign in to continue</p>
          </div>
          <label class="field">
            <span>Email, username or phone</span>
            <input class="input" [(ngModel)]="identifier" (keyup.enter)="submit()" autocomplete="username" />
          </label>
          <label class="field">
            <span>Password</span>
            <div class="pw">
              <input class="input" [type]="show() ? 'text' : 'password'" [(ngModel)]="password"
                     (keyup.enter)="submit()" autocomplete="current-password" />
              <button type="button" (click)="show.set(!show())">
                <span class="ms">{{ show() ? 'visibility_off' : 'visibility' }}</span>
              </button>
            </div>
          </label>
          <a routerLink="/forgot-password" style="align-self:flex-end;font-size:13px">Forgot password?</a>
          @if (error()) { <p class="form-error">{{ error() }}</p> }
          <button class="btn btn-primary" style="justify-content:center" [disabled]="loading()" (click)="submit()">
            @if (loading()) { <span class="spinner"></span> }
            Sign in
          </button>
          <p class="muted">New trader? <a routerLink="/register">Create account</a></p>
        </div>
      </section>
    </div>
  `,
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);

  identifier = '';
  password = '';
  show = signal(false);
  loading = signal(false);
  error = signal('');

  submit() {
    if (!this.identifier.trim() || !this.password) {
      this.error.set('Enter your login and password');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.auth.login(this.identifier.trim(), this.password).subscribe({
      next: () => this.router.navigateByUrl('/dashboard'),
      error: (e) => {
        this.loading.set(false);
        this.error.set(
          e.status === 0 ? 'Cannot reach the server. Is the backend running?'
          : e.status === 403 ? (e.error?.message || 'Account is not active')
          : 'Invalid credentials');
      },
    });
  }
}