import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { HttpParams } from '@angular/common/http';


export interface Client {
  id: number;
  name: string;
  email: string;
  phone: string;
}

// Dati necessari per creare o modificare un cliente.
export interface ClientRequest {
  name: string;
  email: string;
  phone: string;
}

// Struttura della risposta paginata di Spring.
export interface ClientPage {
  content: Client[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Injectable({
  providedIn: 'root'
})
export class ClientService {

  private http = inject(HttpClient);

  private apiUrl = '/api/clients';

  getClients(
  page = 0,
  size = 10,
  name = '',
  email = ''
): Observable<ClientPage> {

  let params = new HttpParams()
    .set('page', page)
    .set('size', size);

  if (name.trim()) {
    params = params.set('name', name.trim());
  }

  if (email.trim()) {
    params = params.set('email', email.trim());
  }

  return this.http.get<ClientPage>(this.apiUrl, { params });
}

  // Crea un nuovo cliente nel database.
createClient(client: ClientRequest): Observable<Client> {
  return this.http.post<Client>(this.apiUrl, client);
}

// Aggiorna un cliente esistente.
updateClient(id: number, client: ClientRequest): Observable<Client> {
  return this.http.put<Client>(`${this.apiUrl}/${id}`, client);
}

// Elimina un cliente dal database.
deleteClient(id: number): Observable<void> {
  return this.http.delete<void>(`${this.apiUrl}/${id}`);
}

}
