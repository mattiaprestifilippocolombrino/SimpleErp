
import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { NotificationService } from '../../../../core/services/notification';
import {
  Product,
  ProductRequest,
  ProductService
} from '../../services/product';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [CurrencyPipe],
  templateUrl: './product-list.html',
  styleUrl: './product-list.scss'
})
export class ProductList implements OnInit {

  private productService = inject(ProductService);
  private notificationService = inject(NotificationService);

  // Prodotti caricati dal backend.
  products = signal<Product[]>([]);

  // Ricerca separata per nome e SKU.
  searchName = signal('');
  searchSku = signal('');

  // Paginazione.
  currentPage = signal(0);
  totalPages = signal(0);
  totalProducts = signal(0);
  pageSize = 10;

  // Stato del caricamento e degli errori.
  loading = signal(true);
  error = signal('');

  // Gestione del modulo.
  showForm = signal(false);
  selectedProduct = signal<Product | null>(null);
  saving = signal(false);
  formError = signal('');

  // Prodotto attualmente in eliminazione.
  deletingProductId = signal<number | null>(null);

  ngOnInit(): void {
    this.loadProducts();
  }

  // Carica i prodotti dal backend applicando i filtri.
  loadProducts(page = 0): void {
    this.loading.set(true);
    this.error.set('');

    this.productService.getProducts(
      page,
      this.pageSize,
      this.searchName(),
      this.searchSku()
    ).subscribe({
      next: response => {
        this.products.set(response.content);
        this.totalProducts.set(response.totalElements);
        this.currentPage.set(response.number);
        this.totalPages.set(response.totalPages);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Impossibile caricare i prodotti.');
        this.loading.set(false);
      }
    });
  }

  // Cerca per nome ripartendo dalla prima pagina.
  onSearchName(value: string): void {
    this.searchName.set(value);
    this.loadProducts(0);
  }

  // Cerca per SKU ripartendo dalla prima pagina.
  onSearchSku(value: string): void {
    this.searchSku.set(value);
    this.loadProducts(0);
  }

  // Passa alla pagina precedente.
  previousPage(): void {
    if (this.currentPage() > 0) {
      this.loadProducts(this.currentPage() - 1);
    }
  }

  // Passa alla pagina successiva.
  nextPage(): void {
    if (this.currentPage() + 1 < this.totalPages()) {
      this.loadProducts(this.currentPage() + 1);
    }
  }

  // Apre il modulo per creare un prodotto.
  openCreateForm(): void {
    this.selectedProduct.set(null);
    this.formError.set('');
    this.showForm.set(true);
  }

  // Apre il modulo per modificare un prodotto.
  openEditForm(product: Product): void {
    this.selectedProduct.set(product);
    this.formError.set('');
    this.showForm.set(true);
  }

  // Chiude il modulo.
  closeForm(): void {
    this.showForm.set(false);
    this.selectedProduct.set(null);
  }

  // Crea o aggiorna un prodotto.
  onSaveProduct(event: Event): void {
    event.preventDefault();

    const form = event.target as HTMLFormElement;
    const data = new FormData(form);

    const product: ProductRequest = {
      name: String(data.get('name') ?? ''),
      description: String(data.get('description') ?? ''),
      sku: String(data.get('sku') ?? ''),
      price: Number(data.get('price')),
      stockQuantity: Number(data.get('stockQuantity')),
      active: data.get('active') === 'on'
    };

    this.saving.set(true);
    this.formError.set('');

    const selected = this.selectedProduct();

    const request = selected
      ? this.productService.updateProduct(selected.id, product)
      : this.productService.createProduct(product);

    request.subscribe({
      next: () => {
        this.notificationService.success(
          selected ? 'Prodotto modificato correttamente!' : 'Prodotto creato correttamente!'
        );
        this.saving.set(false);
        this.closeForm();
        this.loadProducts();
      },
      error: () => {
        this.saving.set(false);
        this.formError.set(
          'Impossibile salvare il prodotto. Controlla i dati inseriti.'
        );
      }
    });
  }

  // Elimina un prodotto dopo aver chiesto conferma.
  deleteProduct(product: Product): void {
    const confirmed = window.confirm(
      `Vuoi davvero eliminare il prodotto "${product.name}"?`
    );

    if (!confirmed) {
      return;
    }

    this.deletingProductId.set(product.id);
    this.error.set('');

    this.productService.deleteProduct(product.id).subscribe({
      next: () => {
        this.notificationService.success('Prodotto eliminato correttamente!');
        this.deletingProductId.set(null);
        this.loadProducts();
      },
      error: () => {
        this.deletingProductId.set(null);
        this.error.set(
          'Impossibile eliminare il prodotto. Potrebbe essere associato a degli ordini.'
        );
      }
    });
  }
}
