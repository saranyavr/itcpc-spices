import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { badgeClass } from '../core/api.util';

export interface Col {
  key: string;
  label: string;
  type?: 'text' | 'money' | 'number' | 'date' | 'datetime' | 'badge';
}

const humanize = (k: string) =>
  k.replace(/([A-Z])/g, ' $1').replace(/_/g, ' ').replace(/^./, (c) => c.toUpperCase());

function guess(key: string, v: unknown): Col['type'] {
  if (typeof v === 'number') {
    if (/amount|price|total|cost|value/i.test(key)) return 'money';
    if (/quantity|qty|tons|weight/i.test(key)) return 'number';
    return 'text';
  }
  if (typeof v === 'string') {
    if (/(at|time)$/i.test(key) && !isNaN(Date.parse(v))) return 'datetime';
    if (/date/i.test(key) && !isNaN(Date.parse(v))) return 'date';
    if (/status|type/i.test(key)) return 'badge';
  }
  return 'text';
}

@Component({
  selector: 'app-data-table',
  imports: [DecimalPipe, DatePipe],
  template: `
    @if (rows().length) {
      <div class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              @for (c of cols(); track c.key) {
                <th [class.right]="c.type === 'money' || c.type === 'number'">{{ c.label }}</th>
              }
              @if (actionLabel() || action2Label()) { <th></th> }
            </tr>
          </thead>
          <tbody>
            @for (r of rows(); track $index) {
              <tr>
                @for (c of cols(); track c.key) {
                  <td [class.right]="c.type === 'money' || c.type === 'number'">
                    @switch (c.type) {
                      @case ('money') { Rs {{ r[c.key] | number: '1.2-2' }} }
                      @case ('number') { {{ r[c.key] | number: '1.0-3' }} }
                      @case ('date') { {{ r[c.key] | date: 'dd MMM yyyy' }} }
                      @case ('datetime') { {{ r[c.key] | date: 'dd MMM, hh:mm a' }} }
                      @case ('badge') { <span class="badge {{ cls(r[c.key]) }}">{{ r[c.key] }}</span> }
                      @default { {{ r[c.key] ?? '—' }} }
                    }
                  </td>
                }
                @if (actionLabel() || action2Label()) {
                  <td class="right">
                    @if (action2Label() && action2Visible()(r)) {
                      <button class="btn btn-sm btn-primary" (click)="action2.emit(r)">{{ action2Label() }}</button>
                    }
                    @if (actionLabel() && actionVisible()(r)) {
                      <button class="btn btn-sm btn-ghost" (click)="action.emit(r)">{{ actionLabel() }}</button>
                    }
                  </td>
                }
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <div class="empty"><span class="ms">inbox</span><p>{{ emptyText() }}</p></div>
    }
  `,
})
export class DataTable {
  columns = input<Col[] | null>(null);
  rows = input<any[]>([]);
  emptyText = input('Nothing here yet');
  actionLabel = input<string | null>(null);
  actionVisible = input<(r: any) => boolean>(() => true);
  action = output<any>();
  action2Label = input<string | null>(null);
  action2Visible = input<(r: any) => boolean>(() => true);
  action2 = output<any>();
  cls = badgeClass;

  cols = computed<Col[]>(() => {
    const given = this.columns();
    if (given) return given;
    const first = this.rows()[0];
    if (!first) return [];
    return Object.keys(first)
      .filter((k) => first[k] === null || typeof first[k] !== 'object')
      .map((k) => ({ key: k, label: humanize(k), type: guess(k, first[k]) }));
  });
}