import { Component, OnInit, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

export interface Field {
  key: string;
  label: string;
  type?: 'text' | 'number' | 'date' | 'datetime-local' | 'select' | 'textarea';
  options?: string[];
  value?: any;
  required?: boolean;
  placeholder?: string;
}

@Component({
  selector: 'app-form-modal',
  imports: [FormsModule],
  template: `
    <div class="modal-back" (click)="closed.emit()">
      <div class="modal" (click)="$event.stopPropagation()">
        <div class="modal-head">
          <h3>{{ title() }}</h3>
          <button class="icon-btn" (click)="closed.emit()"><span class="ms">close</span></button>
        </div>
        @if (hint()) { <p class="hint">{{ hint() }}</p> }
        <div class="form-grid">
          @for (f of fields(); track f.key) {
            <label class="field" [class.span2]="f.type === 'textarea'">
              <span>{{ f.label }}@if (f.required) {<b class="req">*</b>}</span>
              @switch (f.type) {
                @case ('select') {
                  <select class="input" [(ngModel)]="values[f.key]">
                    @for (o of f.options ?? []; track o) { <option [value]="o">{{ o }}</option> }
                  </select>
                }
                @case ('textarea') {
                  <textarea class="input" [(ngModel)]="values[f.key]" [placeholder]="f.placeholder ?? ''"></textarea>
                }
                @default {
                  <input class="input" [type]="f.type ?? 'text'" [(ngModel)]="values[f.key]" [placeholder]="f.placeholder ?? ''" />
                }
              }
            </label>
          }
        </div>
        @if (error()) { <p class="form-error">{{ error() }}</p> }
        <div class="modal-foot">
          <button class="btn btn-ghost" (click)="closed.emit()">Cancel</button>
          <button class="btn btn-primary" [disabled]="busy()" (click)="submit()">
            @if (busy()) { <span class="spinner"></span> }
            {{ submitLabel() }}
          </button>
        </div>
      </div>
    </div>
  `,
})
export class FormModal implements OnInit {
  title = input('');
  hint = input('');
  submitLabel = input('Save');
  fields = input<Field[]>([]);
  busy = input(false);
  save = output<Record<string, any>>();
  closed = output<void>();

  values: Record<string, any> = {};
  error = signal('');

  ngOnInit() {
    for (const f of this.fields()) {
      this.values[f.key] = f.value ?? (f.type === 'select' ? (f.options?.[0] ?? '') : '');
    }
  }

  submit() {
    const out: Record<string, any> = {};
    for (const f of this.fields()) {
      let v = this.values[f.key];
      const empty = v === '' || v == null;
      if (f.required && empty) { this.error.set(`${f.label} is required`); return; }
      if (empty) continue;
      if (f.type === 'number') v = Number(v);
      out[f.key] = v;
    }
    this.error.set('');
    this.save.emit(out);
  }
}