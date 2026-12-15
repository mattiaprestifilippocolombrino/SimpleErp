
import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Observable } from 'rxjs';
import { NotificationService } from '../../../../core/services/notification';

import { Order, OrderService } from '../../services/order';
import { Client, ClientService } from '../../../clients/services/client';
import { Product, ProductService } from '../../../products/services/product';

interface OrderFormItem {
  productId: number | null;
  quantity: number;
}

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './order-list.html',
  styleUrl: './order-list.scss'
})
export class OrderList implements OnInit {

  private orderService = inject(OrderService);
  private clientService = inject(ClientService);
  private productService = inject(ProductService);
  private notificationService = inject(NotificationService);

  // Dati caricati dal backend.
  orders = signal<Order[]>([]);
  clients = signal<Client[]>([]);
  products = signal<Product[]>([]);

  // Stato del caricamento.
  loading = signal(true);
  error = signal('');

  // Paginazione.
  currentPage = signal(0);
  totalPages = signal(0);
  totalOrders = signal(0);
  pageSize = 10;

  // Gestione del modulo di creazione.
  showForm = signal(false);
  saving = signal(false);
  formError = signal('');

  selectedClientId = signal<number | null>(null);

  // Righe prodotto dell'ordine.
  orderItems = signal<OrderFormItem[]>([
    { productId: null, quantity: 1 }
  ]);

  // Gestione dei dettagli.
  selectedOrder = signal<Order | null>(null);
  loadingDetails = signal(false);
  detailsError = signal('');

  // Gestione delle operazioni sugli ordini.
  processingOrderId = signal<number | null>(null);
  actionError = signal('');

  ngOnInit(): void {
    this.loadOrders();
    this.loadClients();
    this.loadProducts();
  }

  // Carica gli ordini dal backend.
  loadOrders(page = 0): void {
    this.loading.set(true);
    this.error.set('');

    this.orderService.getOrders(page, this.pageSize).subscribe({
      next: response => {
        this.orders.set(response.content);
        this.currentPage.set(response.number);
        this.totalPages.set(response.totalPages);
        this.totalOrders.set(response.totalElements);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Impossibile caricare gli ordini.');
        this.loading.set(false);
      }
    });
  }

  // Carica i clienti disponibili.
  loadClients(): void {
    this.clientService.getClients().subscribe({
      next: response => this.clients.set(response.content),
      error: () => this.formError.set('Impossibile caricare i clienti.')
    });
  }

  // Carica i prodotti disponibili.
  loadProducts(): void {
    this.productService.getProducts().subscribe({
      next: response => this.products.set(response.content),
      error: () => this.formError.set('Impossibile caricare i prodotti.')
    });
  }

  // Apre il modulo per creare un ordine.
  openCreateForm(): void {
    this.selectedClientId.set(null);
    this.orderItems.set([{ productId: null, quantity: 1 }]);
    this.formError.set('');
    this.showForm.set(true);
  }

  // Chiude il modulo.
  closeForm(): void {
    this.showForm.set(false);
    this.formError.set('');
  }

  // Aggiorna il cliente selezionato.
  updateClient(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.selectedClientId.set(value ? Number(value) : null);
  }

  // Aggiunge una riga prodotto.
  addItem(): void {
    this.orderItems.update(items => [
      ...items,
      { productId: null, quantity: 1 }
    ]);
  }

  // Rimuove una riga prodotto.
  removeItem(index: number): void {
    this.orderItems.update(items =>
      items.filter((_, i) => i !== index)
    );
  }

  // Aggiorna il prodotto di una riga.
  updateProduct(index: number, event: Event): void {
    const value = (event.target as HTMLSelectElement).value;

    this.orderItems.update(items =>
      items.map((item, i) =>
        i === index
          ? { ...item, productId: value ? Number(value) : null }
          : item
      )
    );
  }

  // Aggiorna la quantità di una riga.
  updateQuantity(index: number, event: Event): void {
    const quantity = Number((event.target as HTMLInputElement).value);

    this.orderItems.update(items =>
      items.map((item, i) =>
        i === index ? { ...item, quantity } : item
      )
    );
  }

  // Crea un nuovo ordine.
  onSaveOrder(event: Event): void {
    event.preventDefault();

    const clientId = this.selectedClientId();
    const items = this.orderItems();

    if (!clientId) {
      this.formError.set('Seleziona un cliente.');
      return;
    }

    if (
      items.length === 0 ||
      items.some(item => !item.productId || item.quantity < 1)
    ) {
      this.formError.set(
        'Seleziona un prodotto e una quantità valida per ogni riga.'
      );
      return;
    }

    this.saving.set(true);
    this.formError.set('');

    this.orderService.createOrder({
      clientId,
      items: items.map(item => ({
        productId: item.productId!,
        quantity: item.quantity
      }))
    }).subscribe({
      next: () => {
        this.notificationService.success('Ordine creato correttamente!');
        this.saving.set(false);
        this.closeForm();
        this.loadOrders();
      },
      error: () => {
        this.saving.set(false);
        this.formError.set(
          'Impossibile creare l’ordine. Verifica la disponibilità dei prodotti e i dati inseriti.'
        );
      }
    });
  }

  // Conferma un ordine.
  confirmOrder(order: Order): void {
    if (!window.confirm(`Confermare l'ordine #${order.id}?`)) {
      return;
    }

    this.processOrder(
      order.id,
      () => this.orderService.confirmOrder(order.id),
      'Ordine confermato correttamente!'
    );
  }

  // Annulla un ordine.
  cancelOrder(order: Order): void {
    if (!window.confirm(`Annullare l'ordine #${order.id}?`)) {
      return;
    }

    this.processOrder(
      order.id,
      () => this.orderService.cancelOrder(order.id),
      'Ordine annullato correttamente!'
    );
  }

  // Gestisce le operazioni sugli ordini.
  private processOrder(
    id: number,
    request: () => Observable<Order>,
    successMessage: string
  ): void {
    this.processingOrderId.set(id);
    this.actionError.set('');

    request().subscribe({
      next: () => {
        this.notificationService.success(successMessage);
        this.processingOrderId.set(null);
        this.loadOrders();
      },
      error: () => {
        this.processingOrderId.set(null);
        this.actionError.set(
          `Impossibile aggiornare l'ordine #${id}. Verifica lo stato e la disponibilità del magazzino.`
        );
      }
    });
  }

  // Recupera i dettagli completi di un ordine.
  viewOrder(order: Order): void {
    this.loadingDetails.set(true);
    this.detailsError.set('');
    this.selectedOrder.set(null);

    this.orderService.getOrderById(order.id).subscribe({
      next: response => {
        this.selectedOrder.set(response);
        this.loadingDetails.set(false);
      },
      error: () => {
        this.detailsError.set('Impossibile caricare i dettagli dell’ordine.');
        this.loadingDetails.set(false);
      }
    });
  }

  // Chiude il dettaglio dell'ordine.
  closeDetails(): void {
    this.selectedOrder.set(null);
    this.detailsError.set('');
  }

  // Passa alla pagina precedente.
  previousPage(): void {
    if (this.currentPage() > 0) {
      this.loadOrders(this.currentPage() - 1);
    }
  }

  // Passa alla pagina successiva.
  nextPage(): void {
    if (this.currentPage() + 1 < this.totalPages()) {
      this.loadOrders(this.currentPage() + 1);
    }
  }
}
