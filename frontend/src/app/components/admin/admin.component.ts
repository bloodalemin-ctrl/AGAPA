import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

interface Campo {
  clave: string;
  etiqueta: string;
  tipo?: 'text' | 'email' | 'password' | 'number' | 'date' | 'time' | 'select' | 'checkbox';
  opciones?: () => { valor: any; texto: string }[];
  solo?: 'crear' | 'editar';
  opcional?: boolean;
}

interface Seccion {
  id: string;
  titulo: string;
  llave: string;
  columnas: { clave: string; etiqueta: string }[];
  campos: Campo[];
  rutaCrear?: string;
}

const fijas = (...v: string[]) => () => v.map(x => ({ valor: x, texto: x }));

/** Panel de administrador: CRUD de las 6 entidades del backend. */
@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.component.html'
})
export class AdminComponent implements OnInit {
  @Input() idUsuario = 0;

  private catalogos: Record<string, any[]> = { usuarios: [], docentes: [], departamentos: [] };

  private docentesOpc = () => this.catalogos['docentes'].map(d => ({ valor: d.id_docente, texto: d.nombre_completo }));

  secciones: Seccion[] = [
    {
      id: 'usuarios', titulo: 'Usuarios', llave: 'id_usuario', rutaCrear: 'usuarios/registro',
      columnas: [
        { clave: 'nombre_completo', etiqueta: 'Nombre' }, { clave: 'correo_institucional', etiqueta: 'Correo' },
        { clave: 'boleta_empleado', etiqueta: 'Boleta / empleado' }, { clave: 'rol', etiqueta: 'Rol' },
        { clave: 'activo', etiqueta: 'Activo' }
      ],
      campos: [
        { clave: 'rol', etiqueta: 'Rol', tipo: 'select', solo: 'crear', opciones: fijas('ALUMNO', 'DOCENTE', 'ADMIN', 'ADMINISTRATIVO') },
        { clave: 'boleta_empleado', etiqueta: 'Boleta / núm. de empleado', solo: 'crear', opcional: true },
        { clave: 'nombre', etiqueta: 'Nombre(s)' },
        { clave: 'primer_apellido', etiqueta: 'Primer apellido' },
        { clave: 'segundo_apellido', etiqueta: 'Segundo apellido', opcional: true },
        { clave: 'correo_institucional', etiqueta: 'Correo institucional', tipo: 'email', solo: 'crear' },
        { clave: 'contrasena', etiqueta: 'Contraseña (al editar, vacía = sin cambio)', tipo: 'password' },
        { clave: 'activo', etiqueta: 'Cuenta activa (permite iniciar sesión)', tipo: 'checkbox', solo: 'editar' }
      ]
    },
    {
      id: 'docentes', titulo: 'Docentes', llave: 'id_docente',
      columnas: [
        { clave: 'nombre_completo', etiqueta: 'Nombre' }, { clave: 'departamento', etiqueta: 'Departamento' },
        { clave: 'cubiculo', etiqueta: 'Cubículo' }, { clave: 'estado', etiqueta: 'Estado' }
      ],
      campos: [
        {
          clave: 'id_usuario', etiqueta: 'Usuario con rol DOCENTE', tipo: 'select', solo: 'crear',
          opciones: () => this.catalogos['usuarios'].filter(u => u.rol === 'DOCENTE')
            .map(u => ({ valor: u.id_usuario, texto: u.nombre_completo }))
        },
        {
          clave: 'id_departamento', etiqueta: 'Departamento', tipo: 'select',
          opciones: () => this.catalogos['departamentos'].map(d => ({ valor: d.id_departamento, texto: d.nombre }))
        },
        { clave: 'cubiculo_numero', etiqueta: 'Cubículo' },
        { clave: 'es_tiempo_completo', etiqueta: 'Tiempo completo', tipo: 'checkbox' }
      ]
    },
    {
      id: 'departamentos', titulo: 'Departamentos', llave: 'id_departamento',
      columnas: [{ clave: 'nombre', etiqueta: 'Nombre' }],
      campos: [{ clave: 'nombre', etiqueta: 'Nombre' }]
    },
    {
      id: 'horarios', titulo: 'Horarios', llave: 'id_horario',
      columnas: [
        { clave: 'docente', etiqueta: 'Docente' }, { clave: 'dia_nombre', etiqueta: 'Día' },
        { clave: 'hora_inicio', etiqueta: 'Inicio' }, { clave: 'hora_fin', etiqueta: 'Fin' }
      ],
      campos: [
        { clave: 'id_docente', etiqueta: 'Docente', tipo: 'select', opciones: this.docentesOpc },
        {
          clave: 'dia_semana', etiqueta: 'Día', tipo: 'select',
          opciones: () => ['Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes'].map((t, i) => ({ valor: i + 1, texto: t }))
        },
        { clave: 'hora_inicio', etiqueta: 'Hora inicio', tipo: 'time' },
        { clave: 'hora_fin', etiqueta: 'Hora fin', tipo: 'time' }
      ]
    },
    {
      id: 'asesorias', titulo: 'Citas', llave: 'id_cita', rutaCrear: 'asesorias/solicitar',
      columnas: [
        { clave: 'alumno_nombre', etiqueta: 'Alumno' }, { clave: 'docente_nombre', etiqueta: 'Docente' },
        { clave: 'materia_tema', etiqueta: 'Tema' }, { clave: 'fecha', etiqueta: 'Fecha' },
        { clave: 'hora', etiqueta: 'Hora' }, { clave: 'estado', etiqueta: 'Estado' }
      ],
      campos: [
        {
          clave: 'id_alumno', etiqueta: 'Alumno', tipo: 'select', solo: 'crear',
          opciones: () => this.catalogos['usuarios'].filter(u => u.rol === 'ALUMNO')
            .map(u => ({ valor: u.id_usuario, texto: u.nombre_completo }))
        },
        { clave: 'id_docente', etiqueta: 'Docente', tipo: 'select', solo: 'crear', opciones: this.docentesOpc },
        { clave: 'materia_tema', etiqueta: 'Materia y tema' },
        { clave: 'fecha', etiqueta: 'Fecha', tipo: 'date' },
        { clave: 'hora', etiqueta: 'Hora de inicio', tipo: 'time' },
        { clave: 'modalidad', etiqueta: 'Modalidad', tipo: 'select', opciones: fijas('PRESENCIAL', 'VIRTUAL') },
        { clave: 'enlace_reunion', etiqueta: 'Enlace de reunión', opcional: true },
        {
          clave: 'estado', etiqueta: 'Estado', tipo: 'select', solo: 'editar',
          opciones: fijas('PENDIENTE', 'ACEPTADA', 'EN_CURSO', 'CONCLUIDA', 'RECHAZADA', 'CANCELADA')
        }
      ]
    },
    {
      id: 'archivos', titulo: 'Archivos', llave: 'id_archivo',
      columnas: [
        { clave: 'nombre_original', etiqueta: 'Nombre' }, { clave: 'tipo_contenido', etiqueta: 'Tipo' },
        { clave: 'tamano_bytes', etiqueta: 'Bytes' }, { clave: 'id_usuario', etiqueta: 'Usuario' },
        { clave: 'id_cita', etiqueta: 'Cita' }
      ],
      campos: []
    }
  ];

  actual = this.secciones[0];
  filas: any[] = [];
  form: any = null;
  // Opciones precalculadas: crear arreglos nuevos en la plantilla provoca NG0103
  opciones: Record<string, { valor: any; texto: string }[]> = {};
  editandoId: number | null = null;
  filtro = '';
  mensaje = '';
  error = '';
  cargando = false;

  constructor(public api: ApiService) {}

  ngOnInit(): void {
    this.abrir(this.actual);
  }

  abrir(s: Seccion): void {
    this.actual = s;
    this.form = null;
    this.filtro = this.mensaje = this.error = '';
    this.filas = [];
    this.cargar();
  }

  cargar(): void {
    const seccion = this.actual;
    this.cargando = true;
    Object.keys(this.catalogos).forEach(k =>
      this.api.listar(k).subscribe({ next: d => { this.catalogos[k] = d; this.prepararOpciones(); }, error: e => this.fallo(e) }));
    this.api.listar(seccion.id).subscribe({
      next: datos => {
        if (this.actual !== seccion) return;
        this.filas = datos;
        this.cargando = false;
      },
      error: e => this.fallo(e)
    });
  }

  private prepararOpciones(): void {
    for (const c of this.actual.campos) {
      if (c.opciones) this.opciones[c.clave] = c.opciones();
    }
  }

  get filasVisibles(): any[] {
    const f = this.filtro.toLowerCase();
    return this.filas.filter(x => !f || this.actual.columnas.some(c => String(this.valor(x, c.clave)).toLowerCase().includes(f)));
  }

  valor(fila: any, clave: string): any {
    if (clave === 'docente') {
      return this.catalogos['docentes'].find(d => d.id_docente === fila.id_docente)?.nombre_completo ?? fila.id_docente;
    }
    const v = fila[clave];
    return typeof v === 'boolean' ? (v ? 'Sí' : 'No') : v ?? '—';
  }

  get camposVisibles(): Campo[] {
    const modo = this.editandoId === null ? 'crear' : 'editar';
    return this.actual.campos.filter(c => !c.solo || c.solo === modo);
  }

  nuevo(): void {
    this.editandoId = null;
    this.form = { activo: true, es_tiempo_completo: true };
    this.mensaje = this.error = '';
    this.prepararOpciones();
  }

  editar(fila: any): void {
    this.editandoId = fila[this.actual.llave];
    this.mensaje = this.error = '';
    this.prepararOpciones();
    this.form = {};
    for (const c of this.actual.campos) this.form[c.clave] = fila[c.clave] ?? null;
    if (this.actual.id === 'docentes') this.form.cubiculo_numero = fila.cubiculo;
    if (this.form.hora) this.form.hora = this.form.hora.slice(0, 5);
  }

  guardar(): void {
    const falta = this.camposVisibles.find(c =>
      !c.opcional && c.tipo !== 'checkbox' && !(c.clave === 'contrasena' && this.editandoId !== null) &&
      (this.form[c.clave] === undefined || this.form[c.clave] === null || this.form[c.clave] === ''));
    if (falta) {
      this.error = `Falta: ${falta.etiqueta}`;
      return;
    }
    const datos: any = {};
    for (const c of this.camposVisibles) datos[c.clave] = this.form[c.clave];
    if (datos.contrasena === null || datos.contrasena === '') delete datos.contrasena;
    const peticion = this.editandoId === null
      ? this.api.crear(this.actual.rutaCrear || this.actual.id, datos)
      : this.api.actualizar(`${this.actual.id}/${this.editandoId}`, datos);
    peticion.subscribe({
      next: () => this.exito(this.editandoId === null ? 'Registro creado.' : 'Cambios guardados.'),
      error: e => this.fallo(e)
    });
  }

  borrar(fila: any): void {
    const id = fila[this.actual.llave];
    if (this.actual.id === 'usuarios' && id === this.idUsuario) {
      this.error = 'No puedes eliminar tu propia cuenta de administrador.';
      return;
    }
    const aviso = ['usuarios', 'docentes'].includes(this.actual.id) ? ' También se borrarán sus citas y horarios.' : '';
    if (!confirm(`¿Eliminar el registro #${id}?${aviso}`)) return;
    this.api.eliminar(`${this.actual.id}/${id}`).subscribe({
      next: () => this.exito('Registro eliminado.'),
      error: e => this.fallo(e)
    });
  }

  subir(evento: Event, id?: number): void {
    const input = evento.target as HTMLInputElement;
    const archivo = input.files?.[0];
    if (!archivo) return;
    const peticion = id ? this.api.reemplazarArchivo(id, archivo) : this.api.subirArchivo(archivo, this.idUsuario);
    peticion.subscribe({
      next: () => this.exito(id ? 'Archivo reemplazado.' : 'Archivo subido.'),
      error: e => this.fallo(e)
    });
    input.value = '';
  }

  private exito(texto: string): void {
    this.form = null;
    this.error = '';
    this.mensaje = texto;
    this.cargar();
  }

  private fallo(e: any): void {
    this.cargando = false;
    this.mensaje = '';
    this.error = e.status === 0 ? 'No se pudo conectar con el servidor.' : e.error?.detail || `Error ${e.status}`;
  }
}
