import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { errMsg } from '../../../core/api.util';
import { AuthService } from '../../../core/auth.service';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="auth">
      <section class="auth-hero">
        <div class="brand">
          <div class="brand-logo"><span class="ms">eco</span></div>
          <div><b>ITCPC Spices</b><small>Cardamom Trade Platform</small></div>
        </div>
        <div>
          <h1>Join the marketplace.</h1>
          <p>Register as a trader. An admin will activate your account.</p>
        </div>
      </section>

      <section class="auth-panel">
        <div class="auth-card">
          @if (done()) {
            <div>
              <h2>Registration received</h2>
              <p class="muted">Your account is pending. You can sign in after an admin activates it.</p>
            </div>
            <a routerLink="/login" class="btn btn-primary" style="justify-content:center">Back to sign in</a>
          } @else {
            <div>
              <h2>Create account</h2>
              <p class="muted">Fill in your details</p>
            </div>

            <label class="field">
              <span>Full name</span>
              <input class="input" [(ngModel)]="fullName" autocomplete="name" />
            </label>
            <label class="field">
              <span>Email</span>
              <input class="input" type="email" [(ngModel)]="email" autocomplete="email" />
            </label>
            <label class="field"> 
              <span>Phone number</span>
              <input class="input" type="tel" [(ngModel)]="phoneNumber" autocomplete="tel" />
            </label>
            <label class="field">
              <span>Trader type</span>
              <select class="input" [(ngModel)]="traderType">
                <option value="" disabled>Select trader type</option>
                @for (t of traderTypes; track t) {
                  <option [value]="t">{{ t }}</option>
                }
              </select>
            </label>
            <label class="field">
              <span>Username (min 4 characters)</span>
              <input class="input" [(ngModel)]="username" autocomplete="username" />
            </label>
            <label class="field">
              <span>Password (min 8 characters)</span>
              <input class="input" type="password" [(ngModel)]="password" autocomplete="new-password" />
            </label>
            <label class="field">
              <span>Confirm password</span>
              <input class="input" type="password" [(ngModel)]="confirm"
                     (keyup.enter)="submit()" autocomplete="new-password" />
            </label>

            @if (error()) { <p class="form-error">{{ error() }}</p> }

            <button class="btn btn-primary" style="justify-content:center" [disabled]="loading()" (click)="submit()">
              @if (loading()) { <span class="spinner"></span> }
              Register
            </button>
            <p class="muted">Already registered? <a routerLink="/login">Sign in</a></p>
          }
        </div>
      </section>
    </div>
  `,
})
export class Register {
  private auth = inject(AuthService);

  fullName = '';
  email = '';
  phoneNumber = '';
  traderType = '';
  username = '';
  password = '';
  confirm = '';

  // >>> Copy the values from TraderType.java (user/entity) into this list <<<
  traderTypes = ['BUYER', 'SELLER'];

  loading = signal(false);
  error = signal('');
  done = signal(false);

  submit() {
    if (!this.fullName.trim() || !this.email.trim() || !this.phoneNumber.trim()
        || !this.traderType || !this.username.trim() || !this.password) {
      this.error.set('Please fill all required fields');
      return;
    }
    if (this.username.trim().length < 4) {
      this.error.set('Username must be at least 4 characters');
      return;
    }
    if (this.password.length < 8) {
      this.error.set('Password must be at least 8 characters');
      return;
    }
    if (this.password !== this.confirm) {
      this.error.set('Passwords do not match');
      return;
    }

    this.loading.set(true);
    this.error.set('');

    this.auth.register({
      fullName: this.fullName.trim(),
      email: this.email.trim(),
      phoneNumber: this.phoneNumber.trim(),
      traderType: this.traderType,
      username: this.username.trim(),
      password: this.password,
    }).subscribe({
      next: () => { this.loading.set(false); this.done.set(true); },
      error: (e) => {
        this.loading.set(false);
        this.error.set(e.status === 0
          ? 'Cannot reach the server. Is the backend running?'
          : errMsg(e, 'Registration failed'));
      },
    });
  }
}