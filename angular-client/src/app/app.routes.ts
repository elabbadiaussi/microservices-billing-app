import { Routes } from '@angular/router';
import { BillDetails } from './pages/bill-details';
import { Bills } from './pages/bills';
import { Customers } from './pages/customers';
import { NewBill } from './pages/new-bill';
import { Products } from './pages/products';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'customers' },
  { path: 'customers', component: Customers },
  { path: 'products', component: Products },
  { path: 'bills', component: Bills },
  { path: 'bills/new', component: NewBill },
  { path: 'bills/:id', component: BillDetails },
  { path: '**', redirectTo: 'customers' },
];
