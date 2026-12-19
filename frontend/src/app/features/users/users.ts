import { Component, OnInit, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { badgeClass, errMsg } from '../../core/api.util';
import { AppUser } from '../../core/models';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-users',
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Users</h1><p>Approve new registrations and manage access</p></div>
      </div>

      <div class="chips">
        @for (f of filters; track f) {
          <button class="pill" [class.on]="filter() === f" (click)="setFilter(f)">{{ f }}</button>
        }
      </div>

      <div class="card">
        @if (rows().length) {
          <div class="table-wrap">
            <table class="table">
              <thead>
                <tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th>Type</th><th>Status</th><th></th></tr>
              </thead>
              <tbody>
                @for (u of rows(); track u.userId) {
                  <tr>
                    <td>{{ u.userId }}</td>
                    <td><b>{{ u.fullName }}</b><br /><small class="muted">{{ u.username }}</small></td>
                    <td>{{ u.email }}</td>
                    <td>{{ u.phoneNumber }}</td>
                    <td>{{ u.role }}</td>
                    <td>{{ u.traderType ?? '—' }}</td>
                    <td><span class="badge {{ cls(u.status) }}">{{ u.status }}</span></td>
                    <td class="right">
                      @if (u.role !== 'ADMIN') {
                        @if (u.status !== 'ACTIVE') {
                          <button class="btn btn-sm btn-primary" [disabled]="busyId() === u.userId" (click)="change(u, 'ACTIVE')">
                            <span class="ms">check_circle</span>Activate
                          </button>
                        }
                        @if (u.status !== 'BLOCKED') {
                          <button class="btn btn-sm btn-danger" style="margin-left:6px" [disabled]="busyId() === u.userId" (click)="change(u, 'BLOCKED')">
                            <span class="ms">block</span>Block
                          </button>
                        }
                      }
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        } @else {
          <div class="empty"><span class="ms">group</span><p>No users in this list</p></div>
        }
      </div>
    </section>
  `,
})
export class Users implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);

  cls = badgeClass;
  filters = ['PENDING', 'ACTIVE', 'BLOCKED', 'ALL'];
  filter = signal('PENDING');
  rows = signal<AppUser[]>([]);
  busyId = signal<number | null>(null);

  ngOnInit() { this.load(); }

  setFilter(f: string) { this.filter.set(f); this.load(); }

  load() {
    const f = this.filter();
    this.api.users(f === 'ALL' ? undefined : f).subscribe({
      next: (r) => this.rows.set(r),
      error: (e) => this.toast.err(errMsg(e, 'Could not load users')),
    });
  }

  change(u: AppUser, status: 'ACTIVE' | 'BLOCKED') {
    const verb = status === 'ACTIVE' ? 'activate' : 'block';
    if (!confirm(`Do you want to ${verb} ${u.fullName}?`)) return;
    this.busyId.set(u.userId);
    this.api.setUserStatus(u.userId, status).subscribe({
      next: () => {
        this.busyId.set(null);
        this.toast.ok(`${u.fullName} is now ${status}`);
        this.load();
      },
      error: (e) => { this.busyId.set(null); this.toast.err(errMsg(e)); },
    });
  }
}