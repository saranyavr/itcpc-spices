import { Component, OnDestroy, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { errMsg } from '../../../core/api.util';
import { AuthService } from '../../../core/auth.service';

const RESEND_SECONDS = 60;

/** Forgot password: 1) registered mobile or email, 2) OTP + new password. */
@Component({
  selector: 'app-forgot-password',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="auth">
      <section class="auth-hero">
        <div class="brand">
          <div class="brand-logo"><span class="ms">eco</span></div>
          <div><b>ITCPC Spices</b><small>Cardamom Trade Platform</small></div>
        </div>
        <div>
          <h1>Reset your password.</h1>
          <p>We will send a one-time code to your registered mobile number or email.</p>
        </div>
        <div class="auth-points">
          <div><span class="ms">sms</span>Enter your registered mobile or email</div>
          <div><span class="ms">pin</span>Enter the 6 digit code you receive</div>
          <div><span class="ms">lock_reset</span>Choose a new password</div>
        </div>
      </section>

      <section class="auth-panel">
        <div class="auth-card">
          @if (step() === 1) {
            <div>
              <h2>Forgot password</h2>
              <p class="muted">Enter your registered mobile number or email</p>
            </div>
            <label class="field">
              <span>Mobile number or email</span>
              <input class="input" [(ngModel)]="identifier" (keyup.enter)="sendOtp()" autocomplete="username" />
            </label>
            @if (error()) { <p class="form-error">{{ error() }}</p> }
            <button class="btn btn-primary" style="justify-content:center" [disabled]="loading()" (click)="sendOtp()">
              @if (loading()) { <span class="spinner"></span> }
              Send OTP
            </button>
          } @else if (step() === 2) {
            <div>
              <h2>Enter OTP</h2>
              <p class="muted">If an account exists for {{ identifier }}, a 6 digit code has been sent. It is valid for 10 minutes.</p>
            </div>
            <label class="field">
              <span>OTP</span>
              <input class="input" inputmode="numeric" maxlength="6" [(ngModel)]="otp" autocomplete="one-time-code" />
            </label>
            <label class="field">
              <span>New password</span>
              <input class="input" type="password" [(ngModel)]="newPassword" autocomplete="new-password" />
            </label>
            <label class="field">
              <span>Confirm new password</span>
              <input class="input" type="password" [(ngModel)]="confirm" (keyup.enter)="reset()" autocomplete="new-password" />
            </label>
            @if (error()) { <p class="form-error">{{ error() }}</p> }
            <button class="btn btn-primary" style="justify-content:center" [disabled]="loading()" (click)="reset()">
              @if (loading()) { <span class="spinner"></span> }
              Save new password
            </button>
            <button class="btn btn-ghost" style="justify-content:center" [disabled]="wait() > 0 || loading()" (click)="sendOtp(true)">
              {{ wait() > 0 ? 'Resend OTP in ' + wait() + 's' : 'Resend OTP' }}
            </button>
          } @else {
            <div>
              <h2>Password updated</h2>
              <p class="muted">You can sign in with your new password now.</p>
            </div>
            <button class="btn btn-primary" style="justify-content:center" (click)="goLogin()">Back to sign in</button>
          }
          @if (step() !== 3) {
            <p class="muted"><a routerLink="/login">Back to sign in</a></p>
          }
        </div>
      </section>
    </div>
  `,
})
export class ForgotPassword implements OnDestroy {
  private auth = inject(AuthService);
  private router = inject(Router);
  private timer: ReturnType<typeof setInterval> | null = null;

  step = signal(1);
  loading = signal(false);
  error = signal('');
  wait = signal(0);

  identifier = '';
  otp = '';
  newPassword = '';
  confirm = '';

  sendOtp(resend = false) {
    if (!this.identifier.trim()) {
      this.error.set('Enter your registered mobile number or email');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.auth.forgotPassword(this.identifier.trim()).subscribe({
      next: () => {
        this.loading.set(false);
        this.step.set(2);
        this.startWait();
        if (resend) this.otp = '';
      },
      error: (e) => {
        this.loading.set(false);
        this.error.set(errMsg(e, 'Could not send OTP'));
      },
    });
  }

  reset() {
    if (!/^\d{6}$/.test(this.otp.trim())) {
      this.error.set('Enter the 6 digit OTP');
      return;
    }
    if (this.newPassword.length < 8) {
      this.error.set('Password must contain at least 8 characters');
      return;
    }
    if (this.newPassword !== this.confirm) {
      this.error.set('Passwords do not match');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.auth.resetPassword({ identifier: this.identifier.trim(), otp: this.otp.trim(), newPassword: this.newPassword }).subscribe({
      next: () => {
        this.loading.set(false);
        this.step.set(3);
      },
      error: (e) => {
        this.loading.set(false);
        this.error.set(errMsg(e, 'Could not reset password'));
      },
    });
  }

  goLogin() { this.router.navigateByUrl('/login'); }

  private startWait() {
    this.stopTimer();
    this.wait.set(RESEND_SECONDS);
    this.timer = setInterval(() => {
      this.wait.update((n) => n - 1);
      if (this.wait() <= 0) this.stopTimer();
    }, 1000);
  }

  private stopTimer() {
    if (this.timer) clearInterval(this.timer);
    this.timer = null;
  }

  ngOnDestroy() { this.stopTimer(); }
}
