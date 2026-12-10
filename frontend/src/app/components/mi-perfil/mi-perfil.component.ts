import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

/** Consulta y edición de los datos propios (PUT /usuarios/{id}). */
@Component({
  selector: 'app-mi-perfil',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="panel-gestion">
      <h2>👤 Mi perfil</h2>
      <p *ngIf="!u && !error">Cargando…</p>
      <form *ngIf="u" class="formulario" (ngSubmit)="guardar()">
        <p>{{ u.correo_institucional }} · {{ u.rol }} · {{ u.boleta_empleado }}</p>
        <label><span>Nombre(s)</span><input name="nombre" [(ngModel)]="u.nombre" required /></label>
        <label><span>Primer apellido</span><input name="ap1" [(ngModel)]="u.primer_apellido" required /></label>
        <label><span>Segundo apellido</span><input name="ap2" [(ngModel)]="u.segundo_apellido" /></label>
        <label><span>Nueva contraseña (opcional, mínimo 6)</span>
          <input name="pass" type="password" autocomplete="new-password" [(ngModel)]="contrasena" /></label>
        <button type="submit" class="btn">💾 Guardar cambios</button>
      </form>
      <p *ngIf="mensaje" class="aviso ok">{{ mensaje }}</p>
      <p *ngIf="error" class="aviso mal">{{ error }}</p>
    </div>`
})
export class MiPerfilComponent implements OnInit {
  @Input() idUsuario = 0;
  u: any = null;
  contrasena = '';
  mensaje = '';
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.api.listar(`usuarios/${this.idUsuario}`).subscribe({
      next: u => this.u = u,
      error: e => this.error = e.error?.detail || 'No se pudo cargar tu perfil.'
    });
  }

  guardar(): void {
    this.mensaje = this.error = '';
    const datos: any = {
      nombre: this.u.nombre, primer_apellido: this.u.primer_apellido, segundo_apellido: this.u.segundo_apellido
    };
    if (this.contrasena) datos.contrasena = this.contrasena;
    this.api.actualizar(`usuarios/${this.idUsuario}`, datos).subscribe({
      next: () => { this.mensaje = 'Datos guardados.'; this.contrasena = ''; },
      error: e => this.error = e.error?.detail || 'No se pudieron guardar los datos.'
    });
  }
}
