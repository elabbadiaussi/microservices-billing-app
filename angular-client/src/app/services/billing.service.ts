import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map } from 'rxjs';
import { Bill, BillRequest, Customer, Product } from '../models/billing';

/** Toutes les requêtes passent par la gateway, qui trouve chaque service par son nom dans Eureka. */
const GATEWAY_URL = 'http://localhost:8888';
const CUSTOMERS_URL = `${GATEWAY_URL}/CUSTOMER-SERVICE/api/customers`;
const PRODUCTS_URL = `${GATEWAY_URL}/INVENTORY-SERVICE/api/products`;
const BILLS_URL = `${GATEWAY_URL}/BILLING-SERVICE/api/bills`;

@Injectable({ providedIn: 'root' })
export class BillingService {
  private http = inject(HttpClient);
  /** Spring Data REST renvoie 20 lignes par page si la taille n'est pas précisée. */
  private page = { params: { size: 500 } };

  getCustomers() {
    return this.http
      .get<{ _embedded: { customers: Customer[] } }>(CUSTOMERS_URL, this.page)
      .pipe(map((response) => response._embedded.customers));
  }

  addCustomer(customer: Omit<Customer, 'id'>) {
    return this.http.post<Customer>(CUSTOMERS_URL, customer);
  }

  getProducts() {
    return this.http
      .get<{ _embedded: { products: Product[] } }>(PRODUCTS_URL, this.page)
      .pipe(map((response) => response._embedded.products));
  }

  addProduct(product: Omit<Product, 'id'>) {
    return this.http.post<Product>(PRODUCTS_URL, product);
  }

  getBills() {
    return this.http.get<Bill[]>(BILLS_URL);
  }

  getBill(id: string) {
    return this.http.get<Bill>(`${BILLS_URL}/${id}`);
  }

  createBill(bill: BillRequest) {
    return this.http.post<Bill>(BILLS_URL, bill);
  }
}
