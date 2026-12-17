import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Product } from '../models/billing';
import { BillingService } from '../services/billing.service';

@Component({
  imports: [DecimalPipe, FormsModule],
  template: `
    <h1 class="h3 mb-3">Produits</h1>
    @if (error()) {
      <div class="alert alert-danger">{{ error() }}</div>
    }
    <form #form="ngForm" class="row g-2 mb-3" (ngSubmit)="add()">
      <div class="col-sm-4">
        <input class="form-control" name="name" aria-label="Nom" placeholder="Nom"  required [(ngModel)]="product.name" />
      </div>
      <div class="col-sm-2">
        <input class="form-control" name="price" aria-label="Prix" placeholder="Prix" type="number" min="0.01" step="0.01" required [(ngModel)]="product.price" />
      </div>
      <div class="col-sm-2">
        <input class="form-control" name="quantity" aria-label="Stock" placeholder="Stock" type="number" min="0" step="1" required [(ngModel)]="product.quantity" />
      </div>
      <div class="col-auto">
        <button class="btn btn-primary" [disabled]="form.invalid || saving()">Ajouter</button>
      </div>
    </form>
    @if (products(); as list) {
      <div class="card table-responsive">
        <table class="table mb-0">
          <thead>
            <tr><th>Id</th><th>Nom</th><th class="text-end">Prix</th><th class="text-end">Stock</th></tr>
          </thead>
          <tbody>
            @for (product of list; track product.id) {
              <tr>
                <td>{{ product.id }}</td>
                <td>{{ product.name }}</td>
                <td class="text-end">{{ product.price | number: '1.2-2' }}</td>
                <td class="text-end">{{ product.quantity }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Products {
  private billing = inject(BillingService);
  protected products = signal<Product[] | null>(null);
  protected error = signal('');
  protected saving = signal(false);
  protected product = { name: '', price: null as unknown as number, quantity: null as unknown as number };

  constructor() {
    this.load();
  }

  private load() {
    this.billing.getProducts().subscribe({
      next: (list) => this.products.set(list),
      error: () => this.error.set('Impossible de charger les produits.'),
    });
  }

  protected add() {
    this.saving.set(true);
    this.billing.addProduct(this.product).subscribe({
      next: () => {
        this.saving.set(false);
        this.error.set('');
        this.product = { name: '', price: null as unknown as number, quantity: null as unknown as number };
        this.load();
      },
      error: () => {
        this.saving.set(false);
        this.error.set("L'ajout a été refusé. Vérifiez les valeurs saisies.");
      },
    });
  }
}
