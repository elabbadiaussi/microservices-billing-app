import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Customer, Product } from '../models/billing';
import { BillingService } from '../services/billing.service';

@Component({
  imports: [DecimalPipe, FormsModule, RouterLink],
  template: `
    <h1 class="h3 mb-3">Nouvelle facture</h1>
    @if (error()) {
      <div class="alert alert-danger">{{ error() }}</div>
    }
    @if (data(); as data) {
      <form (ngSubmit)="save()">
        <label class="form-label" for="customer">Client</label>
        <select id="customer" name="customer" class="form-select mb-3" [(ngModel)]="customerId">
          <option [ngValue]="null" disabled>Choisir un client</option>
          @for (customer of data.customers; track customer.id) {
            <option [ngValue]="customer.id">{{ customer.name }}</option>
          }
        </select>
        <div class="card table-responsive mb-3">
          <table class="table mb-0 align-middle">
            <thead>
              <tr><th>Produit</th><th class="text-end">Prix</th><th class="text-end">Quantité</th></tr>
            </thead>
            <tbody>
              @for (product of data.products; track product.id) {
                <tr>
                  <td>{{ product.name }}</td>
                  <td class="text-end">{{ product.price | number: '1.2-2' }}</td>
                  <td>
                    <input
                      class="form-control ms-auto"
                      style="width: 6rem"
                      type="number"
                      min="0"
                      [name]="'quantity-' + product.id"
                      [attr.aria-label]="'Quantité ' + product.name"
                      [(ngModel)]="quantities[product.id]"
                    />
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
        <button class="btn btn-primary me-3" [disabled]="customerId === null || !items.length || saving()">
          Créer la facture
        </button>
        <a routerLink="/bills">Annuler</a>
      </form>
    }
  `,
})
export class NewBill {
  private billing = inject(BillingService);
  private router = inject(Router);
  protected data = signal<{ customers: Customer[]; products: Product[] } | null>(null);
  protected error = signal('');
  protected saving = signal(false);
  protected customerId: number | null = null;
  protected quantities: Record<number, number | null> = {};

  constructor() {
    forkJoin({ customers: this.billing.getCustomers(), products: this.billing.getProducts() }).subscribe({
      next: (data) => this.data.set(data),
      error: () => this.error.set('Impossible de charger les clients et les produits.'),
    });
  }

  /** Seuls les produits avec une quantité entrent dans la facture. */
  protected get items() {
    return Object.entries(this.quantities)
      .map(([productId, quantity]) => ({ productId: Number(productId), quantity: quantity ?? 0 }))
      .filter((item) => item.quantity > 0);
  }

  protected save() {
    if (this.customerId === null) {
      return;
    }
    this.saving.set(true);
    this.billing.createBill({ customerId: this.customerId, items: this.items }).subscribe({
      next: (bill) => this.router.navigate(['/bills', bill.id]),
      error: () => {
        this.saving.set(false);
        this.error.set("La facture n'a pas pu être créée.");
      },
    });
  }
}
