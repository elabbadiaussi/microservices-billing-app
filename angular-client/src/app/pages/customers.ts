import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Customer } from '../models/billing';
import { BillingService } from '../services/billing.service';

@Component({
  imports: [FormsModule],
  template: `
    <h1 class="h3 mb-3">Clients</h1>
    @if (error()) {
      <div class="alert alert-danger">{{ error() }}</div>
    }
    <form #form="ngForm" class="row g-2 mb-3" (ngSubmit)="add()">
      <div class="col-sm-4">
        <input class="form-control" name="name" aria-label="Nom" placeholder="Nom"  required [(ngModel)]="customer.name" />
      </div>
      <div class="col-sm-4">
        <input class="form-control" name="email" aria-label="E-mail" placeholder="E-mail" type="email" email required [(ngModel)]="customer.email" />
      </div>
      <div class="col-auto">
        <button class="btn btn-primary" [disabled]="form.invalid || saving()">Ajouter</button>
      </div>
    </form>
    @if (customers(); as list) {
      <div class="card table-responsive">
        <table class="table mb-0">
          <thead>
            <tr><th>Id</th><th>Nom</th><th>E-mail</th></tr>
          </thead>
          <tbody>
            @for (customer of list; track customer.id) {
              <tr>
                <td>{{ customer.id }}</td>
                <td>{{ customer.name }}</td>
                <td>{{ customer.email }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Customers {
  private billing = inject(BillingService);
  protected customers = signal<Customer[] | null>(null);
  protected error = signal('');
  protected saving = signal(false);
  protected customer = { name: '', email: '' };

  constructor() {
    this.load();
  }

  private load() {
    this.billing.getCustomers().subscribe({
      next: (list) => this.customers.set(list),
      error: () => this.error.set('Impossible de charger les clients.'),
    });
  }

  protected add() {
    this.saving.set(true);
    this.billing.addCustomer(this.customer).subscribe({
      next: () => {
        this.saving.set(false);
        this.error.set('');
        this.customer = { name: '', email: '' };
        this.load();
      },
      error: () => {
        this.saving.set(false);
        this.error.set("L'ajout a été refusé. Vérifiez les valeurs saisies.");
      },
    });
  }
}
