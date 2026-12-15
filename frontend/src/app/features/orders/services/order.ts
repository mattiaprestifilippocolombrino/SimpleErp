import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient, HttpParams } from '@angular/common/http';

// Stati possibili di un ordine.
export type OrderStatus =
  | 'PENDING'
  | 'CONFIRMED'
  | 'SHIPPED'
  | 'DELIVERED'
  | 'CANCELLED';

// Singolo prodotto all'interno di un ordine.
export interface OrderItem {
  id: number;
  productId: number;
  productName: string;
  sku: string;
  quantity: number;
  unitPrice: number;
  subtotal: number;
}

// Ordine restituito dal backend.
export interface Order {
  id: number;
  clientId: number;
  clientName: string;
  orderDate: string;
  status: OrderStatus;
  totalAmount: number;
  items: OrderItem[];
}

// Dati necessari per creare un ordine.
export interface OrderItemRequest {
  productId: number;
  quantity: number;
}

export interface OrderRequest {
  clientId: number;
  items: OrderItemRequest[];
}

// Risposta paginata di Spring Boot.
export interface OrderPage {
  content: Order[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Injectable({
  providedIn: 'root'
})
export class OrderService {

  private http = inject(HttpClient);
  private apiUrl = '/api/orders';

  getOrders(page = 0, size = 10): Observable<OrderPage> {
  const params = new HttpParams()
    .set('page', page)
    .set('size', size)
    .set('sort', 'orderDate,desc');

  return this.http.get<OrderPage>(this.apiUrl, { params });
}

  getOrderById(id: number): Observable<Order> {
    return this.http.get<Order>(`${this.apiUrl}/${id}`);
  }

  getOrdersByClient(clientId: number): Observable<OrderPage> {
    return this.http.get<OrderPage>(
      `${this.apiUrl}/client/${clientId}`
    );
  }

  createOrder(order: OrderRequest): Observable<Order> {
    return this.http.post<Order>(this.apiUrl, order);
  }

  confirmOrder(id: number): Observable<Order> {
    return this.http.post<Order>(`${this.apiUrl}/${id}/confirm`, {});
  }

  cancelOrder(id: number): Observable<Order> {
    return this.http.post<Order>(`${this.apiUrl}/${id}/cancel`, {});
  }
}