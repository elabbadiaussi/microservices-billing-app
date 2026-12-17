import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar navbar-expand navbar-dark bg-dark mb-4">
      <div class="container">
        <a class="navbar-brand" routerLink="/">Facturation</a>
        <div class="navbar-nav me-auto">
          <a class="nav-link" routerLink="/customers" routerLinkActive="active">Clients</a>
          <a class="nav-link" routerLink="/products" routerLinkActive="active">Produits</a>
          <a class="nav-link" routerLink="/bills" routerLinkActive="active">Factures</a>
        </div>
      </div>
    </nav>
    <main class="container pb-5">
      <router-outlet />
    </main>
  `,
})
export class App {}
