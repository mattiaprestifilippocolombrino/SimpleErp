
import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    // Reindirizza la pagina iniziale alla Dashboard.
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    // Dashboard
    path: 'dashboard',
    loadComponent: () =>
      import('./features/dashboard/pages/dashboard/dashboard')
        .then(component => component.Dashboard)
  },
  {
    // Gestione clienti
    path: 'clients',
    loadComponent: () =>
      import('./features/clients/pages/client-list/client-list')
        .then(component => component.ClientList)
  },
  {
  // Gestione prodotti
  path: 'products',
  loadComponent: () =>
    import('./features/products/pages/product-list/product-list')
      .then(component => component.ProductList)
},
{
  path: 'orders',
  loadComponent: () =>
    import('./features/orders/pages/order-list/order-list')
      .then(component => component.OrderList)
}
];
