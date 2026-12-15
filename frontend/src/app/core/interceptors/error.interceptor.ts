import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { NotificationService } from '../services/notification';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {

  const notificationService = inject(NotificationService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {

      let message = 'Si è verificato un errore. Riprova.';

      if (error.status === 0) {
        message = 'Server non raggiungibile. Verifica la connessione.';
      } else if (error.status === 400) {
        message = 'Dati non validi. Controlla i campi inseriti.';
      } else if (error.status === 404) {
        message = 'La risorsa richiesta non è stata trovata.';
      } else if (error.status === 409) {
        message = 'Operazione non consentita: esiste un conflitto sui dati.';
      } else if (error.status >= 500) {
        message = 'Errore interno del server.';
      }

      notificationService.error(message);

      return throwError(() => error);
    })
  );
};