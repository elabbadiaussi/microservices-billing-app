import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Bill } from '../models/billing';
import { BillingService } from '../services/billing.service';

@Component({
  imports: [DatePipe, DecimalPipe, RouterLink],
  template: `
    @if (error()) {
      <div class="alert alert-danger">Impossible de charger la facture.</div>
    }
    @if (bill(); as bill) {
      <h1 class="h3 mb-1">Facture n° {{ bill.id }}</h1>
      <p class="text-secondary">
        {{ bill.billingDate | date: 'dd/MM/yyyy' }}, {{ bill.customer.name }} ({{ bill.customer.email }})
      </p>
      <div class="card table-responsive mb-3">
        <table class="table mb-0">
          <thead>
            <tr><th>Produit</th><th class="text-end">Prix</th><th class="text-end">Quantité</th><th class="text-end">Montant</th></tr>
          </thead>
          <tbody>
            @for (item of bill.items; track $index) {
              <tr>
                <td>{{ item.productName }}</td>
                <td class="text-end">{{ item.unitPrice | number: '1.2-2' }}</td>
                <td class="text-end">{{ item.quantity }}</td>
                <td class="text-end">{{ item.unitPrice * item.quantity | number: '1.2-2' }}</td>
              </tr>
            }
          </tbody>
          <tfoot>
            <tr><th colspan="3">Total</th><th class="text-end">{{ bill.total | number: '1.2-2' }}</th></tr>
          </tfoot>
        </table>
      </div>
    }
    <a routerLink="/bills">Retour aux factures</a>
  `,
})
export class BillDetails implements OnInit {
  private billing = inject(BillingService);
  /** Identifiant lu dans l'adresse de la page. */
  readonly id = input.required<string>();
  protected bill = signal<Bill | null>(null);
  protected error = signal(false);

  ngOnInit() {
    this.billing
      .getBill(this.id())
      .subscribe({ next: (bill) => this.bill.set(bill), error: () => this.error.set(true) });
  }
}
