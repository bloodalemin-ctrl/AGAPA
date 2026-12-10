import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api.service';

/** Archivos adjuntos a una cita: ver, descargar y subir. */
@Component({
  selector: 'app-archivos-cita',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="adjuntos">
      <a *ngFor="let a of archivos" [href]="api.urlDescarga(a.id_archivo)">📎 {{ a.nombre_original }}</a>
      <label class="btn chico gris">{{ subiendo ? 'Subiendo…' : 'Adjuntar archivo' }}
        <input type="file" hidden accept=".pdf,.png,.jpg,.jpeg,.txt" [disabled]="subiendo" (change)="subir($event)" />
      </label>
      <p *ngIf="error" class="aviso mal">{{ error }}</p>
    </div>`
})
export class ArchivosCitaComponent implements OnInit {
  @Input() idCita = 0;
  @Input() idUsuario = 0;
  archivos: any[] = [];
  subiendo = false;
  error = '';

  constructor(public api: ApiService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.api.listar('archivos').subscribe({
      next: lista => this.archivos = lista.filter((a: any) => a.id_cita === this.idCita),
      error: () => this.error = 'No se pudieron cargar los adjuntos.'
    });
  }

  subir(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    const archivo = input.files?.[0];
    if (!archivo) return;
    this.subiendo = true;
    this.error = '';
    this.api.subirArchivo(archivo, this.idUsuario, this.idCita).subscribe({
      next: () => { this.subiendo = false; this.cargar(); },
      error: e => { this.subiendo = false; this.error = e.error?.detail || 'No se pudo subir el archivo.'; }
    });
    input.value = '';
  }
}
