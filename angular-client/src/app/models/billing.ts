export interface Customer {
  id: number;
  name: string;
  email: string;
}

export interface Product {
  id: number;
  name: string;
  price: number;
  quantity: number;
}

export interface Bill {
  id: number;
  billingDate: string;
  customer: Customer;
  total: number;
  items: { productId: number; productName: string; unitPrice: number; quantity: number }[];
}

export interface BillRequest {
  customerId: number;
  items: { productId: number; quantity: number }[];
}
