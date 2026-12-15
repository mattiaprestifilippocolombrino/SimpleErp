
import { Component, signal, OnInit, inject } from '@angular/core';
import { Client, ClientRequest, ClientService } from '../../services/client';
import { NotificationService } from '../../../../core/services/notification';

@Component({
  selector: 'app-client-list',
  standalone: true,
  imports: [],
  templateUrl: './client-list.html',
  styleUrl: './client-list.scss'
})
export class ClientList implements OnInit {

  private clientService = inject(ClientService);
  private notificationService = inject(NotificationService);

  // Clienti caricati dal backend.
  clients = signal<Client[]>([]);

  // Cliente selezionato per la modifica.
  selectedClient = signal<Client | null>(null);

  // Ricerca e paginazione.
  searchTerm = signal('');
  currentPage = signal(0);
  totalPages = signal(0);
  totalClients = signal(0);
  pageSize = 10;

  // Stato del caricamento e degli errori.
  loading = signal(true);
  error = signal('');

  // Gestione del modulo di creazione e modifica.
  showCreateForm = signal(false);
  saving = signal(false);
  formError = signal('');

  // ID del cliente attualmente in eliminazione.
  deletingClientId = signal<number | null>(null);

  ngOnInit(): void {
    this.loadClients();
  }

  // Carica i clienti dal backend.
  loadClients(page = 0): void {
    this.loading.set(true);
    this.error.set('');

    this.clientService.getClients(
      page,
      this.pageSize,
      this.searchTerm()
    ).subscribe({
      next: response => {
        this.clients.set(response.content);
        this.totalClients.set(response.totalElements);
        this.currentPage.set(response.number);
        this.totalPages.set(response.totalPages);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Impossibile caricare i clienti.');
        this.loading.set(false);
      }
    });
  }

  // Esegue la ricerca ripartendo dalla prima pagina.
  onSearch(value: string): void {
    this.searchTerm.set(value);
    this.loadClients(0);
  }

  // Passa alla pagina precedente.
  previousPage(): void {
    if (this.currentPage() > 0) {
      this.loadClients(this.currentPage() - 1);
    }
  }

  // Passa alla pagina successiva.
  nextPage(): void {
    if (this.currentPage() + 1 < this.totalPages()) {
      this.loadClients(this.currentPage() + 1);
    }
  }

  // Apre il modulo per creare un cliente.
  openCreateForm(): void {
    this.selectedClient.set(null);
    this.formError.set('');
    this.showCreateForm.set(true);
  }

  // Apre il modulo con i dati del cliente selezionato.
  openEditForm(client: Client): void {
    this.selectedClient.set(client);
    this.formError.set('');
    this.showCreateForm.set(true);
  }

  // Chiude il modulo.
  closeCreateForm(): void {
    this.showCreateForm.set(false);
    this.selectedClient.set(null);
  }

  // Crea un nuovo cliente oppure aggiorna quello selezionato.
  onCreateClient(event: Event): void {
    event.preventDefault();

    const form = event.target as HTMLFormElement;
    const formData = new FormData(form);

    const client: ClientRequest = {
      name: String(formData.get('name') ?? ''),
      email: String(formData.get('email') ?? ''),
      phone: String(formData.get('phone') ?? '')
    };

    this.saving.set(true);
    this.formError.set('');

    const selected = this.selectedClient();

    const request = selected
      ? this.clientService.updateClient(selected.id, client)
      : this.clientService.createClient(client);

    request.subscribe({
      next: () => {
        this.notificationService.success(
          selected ? 'Cliente modificato correttamente!' : 'Cliente creato correttamente!'
        );
        this.saving.set(false);
        this.closeCreateForm();
        form.reset();
        this.loadClients();
      },
      error: () => {
        this.saving.set(false);
        this.formError.set('Impossibile salvare il cliente. Riprova.');
      }
    });
  }

  // Elimina un cliente dopo aver chiesto conferma.
  deleteClient(client: Client): void {
    const confirmed = window.confirm(
      `Vuoi davvero eliminare il cliente "${client.name}"?`
    );

    if (!confirmed) {
      return;
    }

    this.deletingClientId.set(client.id);
    this.error.set('');

    this.clientService.deleteClient(client.id).subscribe({
      next: () => {
        this.notificationService.success('Cliente eliminato correttamente!');
        this.deletingClientId.set(null);
        this.loadClients();
      },
      error: () => {
        this.deletingClientId.set(null);
        this.error.set(
          'Impossibile eliminare il cliente. Potrebbe essere associato a degli ordini.'
        );
      }
    });
  }
}
