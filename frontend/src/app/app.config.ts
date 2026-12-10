import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';

export const appConfig: ApplicationConfig = {
  providers: [
    // Angular 21 no usa zone.js por defecto; sin esto la pantalla no se refresca al responder la API
    provideZoneChangeDetection(),
    provideHttpClient()
  ]
};