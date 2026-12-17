import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Bill } from '../models/billing';
import { BillingService } from '../services/billing.service';

@Component({
  imports: [DatePipe, DecimalPipe, RouterLink],
  template: `
    <div class="d-flex justify-content-between mb-3">
      <h1 class="h3 mb-0">Factures</h1>
      <a class="btn btn-primary" routerLink="/bills/new">Nouvelle facture</a>
    </div>
    @if (error()) {
      <div class="alert alert-danger">Impossible de charger les factures.</div>
    }
    @if (bills(); as list) {
      <div class="card table-responsive">
        <table class="table mb-0">
          <thead>
            <tr><th>N°</th><th>Date</th><th>Client</th><th class="text-end">Total</th><th></th></tr>
          </thead>
          <tbody>
            @for (bill of list; track bill.id) {
              <tr>
                <td>{{ bill.id }}</td>
                <td>{{ bill.billingDate | date: 'dd/MM/yyyy' }}</td>
                <td>{{ bill.customer.name }}</td>
                <td class="text-end">{{ bill.total | number: '1.2-2' }}</td>
                <td class="text-end"><a [routerLink]="['/bills', bill.id]">Détails</a></td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Bills {
  protected bills = signal<Bill[] | null>(null);
  protected error = signal(false);

  constructor() {
    inject(BillingService)
      .getBills()
      .subscribe({ next: (bills) => this.bills.set(bills), error: () => this.error.set(true) });
  }
}
