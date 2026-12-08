import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { errMsg } from '../../core/api.util';
import { AuthService } from '../../core/auth.service';
import { ToastService } from '../../core/toast.service';
import { DataTable } from '../../shared/data-table';
import { Field, FormModal } from '../../shared/form-modal';

@Component({
  selector: 'app-inventory',
  imports: [DecimalPipe, DataTable, FormModal],
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Inventory</h1><p>Cardamom lots in stock</p></div>
        <button class="btn btn-primary" (click)="creating.set(true)"><span class="ms">add</span>Add lot</button>
      </div>

      <div class="grid-stats">
        <div class="card stat"><div class="bubble green"><span class="ms">inventory_2</span></div><div><small>Total lots</small><b>{{ rows().length }}</b></div></div>
        <div class="card stat"><div class="bubble gold"><span class="ms">scale</span></div><div><small>Total quantity</small><b>{{ totalQty() | number: '1.0-3' }}</b></div></div>
        <div class="card stat"><div class="bubble blue"><span class="ms">check_circle</span></div><div><small>Available quantity</small><b>{{ availQty() | number: '1.0-3' }}</b></div></div>
      </div>

      <div class="card">
        <app-data-table [rows]="rows()" emptyText="No lots yet. Add the first one." />
      </div>
    </section>

    @if (creating()) {
      <app-form-modal title="Add stock lot" submitLabel="Add lot" [fields]="fields" [busy]="busy()"
        (save)="create($event)" (closed)="creating.set(false)" />
    }
  `,
})
export class Inventory implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);
  private auth = inject(AuthService);

  rows = signal<any[]>([]);
  creating = signal(false);
  busy = signal(false);

  totalQty = computed(() => this.rows().reduce((s, l) => s + Number(l.totalQuantity ?? 0), 0));
  availQty = computed(() => this.rows().reduce((s, l) => s + Number(l.availableQuantity ?? 0), 0));

  // TODO: match these keys with Swagger -> InventoryLot / create request
  fields: Field[] = [
    { key: 'productName', label: 'Product', value: 'Cardamom', required: true },
    { key: 'grade', label: 'Grade', placeholder: 'e.g. 8mm Bold', required: true },
    { key: 'totalQuantity', label: 'Quantity', type: 'number', required: true },
    { key: 'warehouseLocation', label: 'Warehouse location' },
  ];

  ngOnInit() { this.load(); }

  load() {
    this.api.inventory().subscribe({
      next: (r) => this.rows.set(r),
      error: (e) => this.toast.err(errMsg(e, 'Could not load inventory')),
    });
  }

  create(v: Record<string, any>) {
    this.busy.set(true);
    const body = { ...v, sellerId: this.auth.userId, availableQuantity: v['totalQuantity'], status: 'AVAILABLE' };
    this.api.createLot(body).subscribe({
      next: () => { this.busy.set(false); this.creating.set(false); this.toast.ok('Lot added'); this.load(); },
      error: (e) => { this.busy.set(false); this.toast.err(errMsg(e, 'Could not add lot')); },
    });
  }
}