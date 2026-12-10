import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

/** CU-12 y CU-13: el docente cambia su cubículo y administra sus bloques de atención. */
@Component({
  selector: 'app-mi-horario',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="panel-gestion">
      <h3>🕒 Mi cubículo y horarios de atención</h3>
      <div class="barra">
        <input name="cubiculo" placeholder="Cubículo, ej. C-102" maxlength="20" [(ngModel)]="cubiculo" />
        <button type="button" class="btn" (click)="guardarCubiculo()">Actualizar cubículo</button>
      </div>
      <div class="barra">
        <select [(ngModel)]="dia">
          <option *ngFor="let d of dias; let i = index" [ngValue]="i + 1">{{ d }}</option>
        </select>
        <select [(ngModel)]="bloque">
          <option *ngFor="let b of bloques" [ngValue]="b">{{ b }}</option>
        </select>
        <button type="button" class="btn" (click)="agregar()">➕ Agregar bloque</button>
      </div>
      <p *ngIf="mensaje" class="aviso ok">{{ mensaje }}</p>
      <p *ngIf="error" class="aviso mal">{{ error }}</p>
      <p *ngIf="horarios.length === 0">Aún no tienes bloques registrados.</p>
      <ul class="lista">
        <li *ngFor="let h of horarios">
          <span>{{ h.dia_nombre }} · {{ h.hora_inicio }} – {{ h.hora_fin }}</span>
          <button type="button" class="btn chico rojo" (click)="quitar(h.id_horario)">Eliminar</button>
        </li>
      </ul>
    </div>`
})
export class MiHorarioComponent implements OnInit {
  @Input() idDocente = 0;
  @Output() cambio = new EventEmitter<void>();

  dias = ['Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes'];
  bloques = ['07:00-08:30', '08:30-10:00', '10:30-12:00', '12:00-13:30', '13:30-15:00', '15:00-16:30', '18:00-19:30', '19:30-21:00'];
  dia = 1;
  bloque = this.bloques[0];
  cubiculo = '';
  horarios: any[] = [];
  mensaje = '';
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.cargar();
    this.api.listar(`docentes/${this.idDocente}`).subscribe({ next: d => this.cubiculo = d.cubiculo, error: e => this.fallo(e) });
  }

  cargar(): void {
    this.api.getHorariosDocente(this.idDocente).subscribe({
      next: d => this.horarios = d.horarios_atencion || [],
      error: e => this.fallo(e)
    });
  }

  guardarCubiculo(): void {
    this.api.actualizarCubiculo(this.idDocente, this.cubiculo.trim()).subscribe({
      next: () => this.exito('Cubículo actualizado.'),
      error: e => this.fallo(e)
    });
  }

  agregar(): void {
    const [hora_inicio, hora_fin] = this.bloque.split('-');
    this.api.agregarHorario({ id_docente: this.idDocente, dia_semana: this.dia, hora_inicio, hora_fin }).subscribe({
      next: () => this.exito('Bloque agregado.'),
      error: e => this.fallo(e)
    });
  }

  quitar(id: number): void {
    if (!confirm('¿Eliminar este bloque de atención?')) return;
    this.api.eliminarHorario(id).subscribe({ next: () => this.exito('Bloque eliminado.'), error: e => this.fallo(e) });
  }

  private exito(texto: string): void {
    this.mensaje = texto;
    this.error = '';
    this.cargar();
    this.cambio.emit();
  }

  private fallo(e: any): void {
    this.mensaje = '';
    this.error = e.error?.detail || 'No se pudo completar la operación.';
  }
}
