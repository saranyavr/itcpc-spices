import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { badgeClass, errMsg } from '../../core/api.util';
import { AuthService } from '../../core/auth.service';
import { AppUser } from '../../core/models';
import { ToastService } from '../../core/toast.service';

/** Own profile for every role: ID and account info are read-only, contact details can be edited. */
@Component({
  selector: 'app-profile',
  imports: [FormsModule],
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Profile</h1><p>Your account details</p></div>
      </div>

      @if (user(); as u) {
        <div class="card">
          <div class="card-head"><h3>Account</h3></div>
          <div class="form-grid">
            <div class="field"><span>User ID</span><b>{{ u.userId }}</b></div>
            <div class="field"><span>Username</span><b>{{ u.username }}</b></div>
            <div class="field"><span>Role</span><b>{{ u.role }}</b></div>
            <div class="field"><span>Type</span><b>{{ u.traderType ?? '—' }}</b></div>
            <div class="field"><span>Status</span><div><span class="badge {{ cls(u.status) }}">{{ u.status }}</span></div></div>
          </div>
        </div>

        <div class="card" style="margin-top:16px">
          <div class="card-head"><h3>Contact details</h3></div>
          <div class="form-grid">
            <label class="field"><span>Full name</span><input class="input" [(ngModel)]="form.fullName" /></label>
            <label class="field"><span>Email</span><input class="input" type="email" [(ngModel)]="form.email" /></label>
            <label class="field"><span>Phone number</span><input class="input" [(ngModel)]="form.phoneNumber" /></label>
          </div>
          <div class="modal-foot">
            <button class="btn btn-ghost" [disabled]="busy()" (click)="reset()">Reset</button>
            <button class="btn btn-primary" [disabled]="busy()" (click)="save()">
              @if (busy()) { <span class="spinner"></span> }
              Save changes
            </button>
          </div>
        </div>

        <div class="card" style="margin-top:16px">
          <div class="card-head"><h3>Change password</h3></div>
          <div class="form-grid">
            <label class="field"><span>Current password</span><input class="input" type="password" [(ngModel)]="pw.current" autocomplete="current-password" /></label>
            <label class="field"><span>New password</span><input class="input" type="password" [(ngModel)]="pw.next" autocomplete="new-password" /></label>
            <label class="field"><span>Confirm new password</span><input class="input" type="password" [(ngModel)]="pw.confirm" autocomplete="new-password" /></label>
          </div>
          @if (pwError()) { <p class="form-error">{{ pwError() }}</p> }
          <div class="modal-foot">
            <button class="btn btn-primary" [disabled]="pwBusy()" (click)="changePassword()">
              @if (pwBusy()) { <span class="spinner"></span> }
              Update password
            </button>
          </div>
        </div>
      }
    </section>
  `,
})
export class Profile implements OnInit {
  private api = inject(ApiService);
  private auth = inject(AuthService);
  private toast = inject(ToastService);

  cls = badgeClass;
  user = signal<AppUser | null>(null);
  busy = signal(false);
  form = { fullName: '', email: '', phoneNumber: '' };

  pw = { current: '', next: '', confirm: '' };
  pwBusy = signal(false);
  pwError = signal('');

  ngOnInit() {
    this.api.me().subscribe({
      next: (u) => { this.user.set(u); this.reset(); },
      error: (e) => this.toast.err(errMsg(e, 'Could not load profile')),
    });
  }

  reset() {
    const u = this.user();
    if (u) this.form = { fullName: u.fullName, email: u.email, phoneNumber: u.phoneNumber };
  }

  changePassword() {
    if (!this.pw.current || !this.pw.next) {
      this.pwError.set('Enter your current and new password');
      return;
    }
    if (this.pw.next.length < 8) {
      this.pwError.set('New password must contain at least 8 characters');
      return;
    }
    if (this.pw.next !== this.pw.confirm) {
      this.pwError.set('New passwords do not match');
      return;
    }
    this.pwBusy.set(true);
    this.pwError.set('');
    this.api.changePassword({ currentPassword: this.pw.current, newPassword: this.pw.next }).subscribe({
      next: () => {
        this.pwBusy.set(false);
        this.pw = { current: '', next: '', confirm: '' };
        this.toast.ok('Password updated');
      },
      error: (e) => {
        this.pwBusy.set(false);
        this.pwError.set(errMsg(e, 'Could not update password'));
      },
    });
  }

  save() {
    this.busy.set(true);
    this.api.updateMe(this.form).subscribe({
      next: (u) => {
        this.busy.set(false);
        this.user.set(u);
        this.reset();
        this.auth.setEmail(u.email);
        this.toast.ok('Profile updated');
      },
      error: (e) => { this.busy.set(false); this.toast.err(errMsg(e, 'Could not update profile')); },
    });
  }
}
