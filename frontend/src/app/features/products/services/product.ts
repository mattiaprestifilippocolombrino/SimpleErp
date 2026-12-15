
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

// Rappresenta un prodotto restituito dal backend.
export interface Product {
  id: number;
  name: string;
  description: string | null;
  sku: string;
  price: number;
  stockQuantity: number;
  active: boolean;
}

// Campi richiesti per creare o modificare un prodotto.
export interface ProductRequest {
  name: string;
  description: string;
  sku: string;
  price: number;
  stockQuantity: number;
  active: boolean;
}

// Struttura della risposta paginata.
export interface ProductPage {
  content: Product[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Injectable({
  providedIn: 'root'
})
export class ProductService {

  private http = inject(HttpClient);
  private apiUrl = '/api/products';

  // Recupera i prodotti con ricerca e paginazione.
  getProducts(
    page: number = 0,
    size: number = 10,
    name: string = '',
    sku: string = ''
  ): Observable<ProductPage> {

    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'name,asc');

    if (name.trim()) {
      params = params.set('name', name.trim());
    }

    if (sku.trim()) {
      params = params.set('sku', sku.trim());
    }

    return this.http.get<ProductPage>(this.apiUrl, { params });
  }

  // Crea un nuovo prodotto.
  createProduct(product: ProductRequest): Observable<Product> {
    return this.http.post<Product>(this.apiUrl, product);
  }

  // Aggiorna un prodotto esistente.
  updateProduct(id: number, product: ProductRequest): Observable<Product> {
    return this.http.put<Product>(`${this.apiUrl}/${id}`, product);
  }

  // Elimina un prodotto.
  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
