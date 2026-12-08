import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { badgeClass, errMsg } from '../../core/api.util';
import { ToastService } from '../../core/toast.service';
import { Field, FormModal } from '../../shared/form-modal';

@Component({
  selector: 'app-reporting',
  imports: [DatePipe, FormModal],
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Reports</h1><p>Market and trade summaries</p></div>
        <button class="btn btn-primary" (click)="creating.set(true)"><span class="ms">add</span>Generate report</button>
      </div>

      <div class="cards-grid">
        @for (r of rows(); track $index) {
          <div class="card auction">
            <div class="row-between">
              <span class="lot-pill"><span class="ms">analytics</span>{{ r.title }}</span>
              <span class="badge {{ cls(r.reportType) }}">{{ r.reportType }}</span>
            </div>
            <div class="muted small">
              <span class="ms" style="font-size:16px">date_range</span>
              {{ r.periodStart | date: 'dd MMM' }} – {{ r.periodEnd | date: 'dd MMM yyyy' }}
            </div>
            @if (r.summary) { <p>{{ r.summary }}</p> }
            <div class="muted small">
              By {{ r.generatedBy ?? '—' }}@if (r.generatedAt) { · {{ r.generatedAt | date: 'dd MMM, hh:mm a' }} }
            </div>
          </div>
        } @empty {
          <div class="card" style="grid-column:1/-1"><div class="empty"><span class="ms">analytics</span><p>No reports yet</p></div></div>
        }
      </div>
    </section>

    @if (creating()) {
      <app-form-modal title="Generate report" submitLabel="Generate" [fields]="fields" [busy]="busy()"
        (save)="create($event)" (closed)="creating.set(false)" />
    }
  `,
})
export class Reporting implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);

  cls = badgeClass;
  rows = signal<any[]>([]);
  creating = signal(false);
  busy = signal(false);

  // TODO: match these keys with Swagger -> CreateReportRequest
  fields: Field[] = [
    { key: 'title', label: 'Title', required: true, placeholder: 'e.g. Weekly market summary' },
    { key: 'reportType', label: 'Type', type: 'select', options: ['DAILY', 'WEEKLY', 'MONTHLY'] },
    { key: 'periodStart', label: 'From', type: 'date', required: true },
    { key: 'periodEnd', label: 'To', type: 'date', required: true },
  ];

  ngOnInit() { this.load(); }

  load() {
    this.api.reports().subscribe({
      next: (r) => this.rows.set(r),
      error: (e) => this.toast.err(errMsg(e, 'Could not load reports')),
    });
  }

  create(v: Record<string, any>) {
    this.busy.set(true);
    this.api.createReport(v).subscribe({
      next: () => { this.busy.set(false); this.creating.set(false); this.toast.ok('Report generated'); this.load(); },
      error: (e) => { this.busy.set(false); this.toast.err(errMsg(e, 'Could not generate report')); },
    });
  }
}