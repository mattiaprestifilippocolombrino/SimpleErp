
import { Component, OnInit, inject, signal } from '@angular/core';
import {
  CurrencyPipe,
  DatePipe,
  registerLocaleData
} from '@angular/common';

import localeIt from '@angular/common/locales/it';
import { RouterLink } from '@angular/router';

import { ClientService } from '../../../clients/services/client';
import { ProductService } from '../../../products/services/product';
import { Order, OrderService } from '../../../orders/services/order';

// Registra il formato italiano per date e valute.
registerLocaleData(localeIt);

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard implements OnInit {

  private clientService = inject(ClientService);
  private productService = inject(ProductService);
  private orderService = inject(OrderService);

  totalClients = signal(0);
  totalProducts = signal(0);
  totalOrders = signal(0);
  orderValue = signal(0);

  recentOrders = signal<Order[]>([]);

  today = new Date();
  loading = signal(true);
  error = signal('');

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading.set(true);
    this.error.set('');

    let completedRequests = 0;
    let hasError = false;

    const completeRequest = () => {
      completedRequests++;

      if (completedRequests === 3) {
        this.loading.set(false);

        if (hasError) {
          this.error.set(
            'Alcuni dati non sono stati caricati correttamente.'
          );
        }
      }
    };

    // Carica i clienti.
    this.clientService.getClients().subscribe({
      next: response => {
        this.totalClients.set(response.totalElements);
        completeRequest();
      },
      error: () => {
        hasError = true;
        completeRequest();
      }
    });

    // Carica i prodotti.
    this.productService.getProducts().subscribe({
      next: response => {
        this.totalProducts.set(response.totalElements);
        completeRequest();
      },
      error: () => {
        hasError = true;
        completeRequest();
      }
    });

    // Carica gli ordini.
    this.orderService.getOrders().subscribe({
      next: response => {
        const orders = response.content ?? [];

        this.totalOrders.set(response.totalElements ?? 0);
        this.recentOrders.set(orders.slice(0, 5));

        const total = orders.reduce(
          (sum, order) => sum + Number(order.totalAmount ?? 0),
          0
        );

        this.orderValue.set(total);

        completeRequest();
      },
      error: () => {
        hasError = true;
        completeRequest();
      }
    });
  }
}
