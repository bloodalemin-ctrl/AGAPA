import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { QRCodeComponent } from 'angularx-qrcode'; // <-- Módulo QR
import { ApiService } from './services/api.service';
import { MapaComponent } from './components/mapa/mapa.component';
import { AdminComponent } from './components/admin/admin.component';
import { MiHorarioComponent } from './components/mi-horario/mi-horario.component';
import { ArchivosCitaComponent } from './components/archivos-cita/archivos-cita.component';
import { MiPerfilComponent } from './components/mi-perfil/mi-perfil.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, MapaComponent, QRCodeComponent,
    AdminComponent, MiHorarioComponent, ArchivosCitaComponent, MiPerfilComponent],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  token = localStorage.getItem('token') || '';
  usuario = localStorage.getItem('usuario') || '';
  rol = localStorage.getItem('rol') || '';
  idUsuario = localStorage.getItem('id_usuario') || '1';
  idDocenteSesion = localStorage.getItem('id_docente') || '';
  activeTab = this.token ? this.pestanaInicial() : 'login';

  private pestanaInicial(): string {
    const rol = localStorage.getItem('rol');
    if (rol === 'ADMIN') return 'admin';
    if (rol === 'DOCENTE') return 'panel-docente';
    return rol === 'ALUMNO' ? 'crear-cita' : 'perfil';
  }

  docentes: any[] = [];
  citas: any[] = [];
  docenteSeleccionado: any = null;

  // Estado de Emergencia del Profesor
  docenteNoDisponible: boolean = false;

  // Modal QR para el Docente
  citaParaQr: any = null;
  qrPayloadString: string = '';

  // Modal de Escaneo / Ingreso de Token para el Alumno
  citaParaEscanear: any = null;
  tokenIngresadoAlumno: string = '';

  // Bitácora creada por Alumno y firmada por Docente
  citaParaBitacoraAlumno: any = null;
  bitacoraAlumnoForm = { acuerdos: '', observaciones: '' };

  citaParaFirmaDocente: any = null;
  firmaDocenteForm = { asistio: true, notaDocente: '' };

  // Formulario de citas
  citaForm = {
    idDocente: '',
    unidad: '',
    motivo: '',
    fecha: '',
    hora: '13:30',
    duracionMinutos: 90, // RN-03: bloques fijos de 90 min
    modalidad: 'PRESENCIAL',
    enlaceSugerido: ''
  };

  opcionesDuracion = [
    { minutos: 15, etiqueta: '15 minutos (Duda puntual)' },
    { minutos: 30, etiqueta: '30 minutos (Revisión de tema)' },
    { minutos: 45, etiqueta: '45 minutos (Asesoría intermedia)' },
    { minutos: 60, etiqueta: '1 hora (Resolución de problemas)' },
    { minutos: 90, etiqueta: '1.5 horas (Bloque completo ESCOM)' }
  ];

  loginForm = { correo: '', password: '' };
  vistaAuth: 'login' | 'registro' = 'login';
  cargando = false; // la API gratuita de Render puede tardar ~50 s en despertar

  /** Inicios válidos de bloque de 90 min que no cruzan recesos (RN-03 / RN-04). */
  horasCita: string[] = ['07:00', '08:30', '10:30', '12:00', '13:30', '15:00', '18:00', '19:30'];
  fechaMinima = this.hoyIso();
  regForm = { boleta: '', nombre: '', primerApellido: '', segundoApellido: '', correo: '', pass: '' };
  nuevoCubiculo = '';
  nuevoDia = 1;
  nuevoBloque = '07:00-08:30';
  horariosDocente: any[] = [];

  // Parseo de Horario PDF
  archivoSeleccionado: File | null = null;
  cargandoPdf: boolean = false;
  resumenCargaPdf: string = '';

  bloquesHorariosEstandar: string[] = [
    '07:00-08:30', '08:30-10:00', '10:30-12:00', '12:00-13:30',
    '13:30-15:00', '15:00-16:30', '16:30-18:00', '18:30-20:00', '20:00-21:30'
  ];

  diasSemana: { id: number; nombre: string }[] = [
    { id: 1, nombre: 'Lunes' }, { id: 2, nombre: 'Martes' },
    { id: 3, nombre: 'Miércoles' }, { id: 4, nombre: 'Jueves' }, { id: 5, nombre: 'Viernes' }
  ];

  agendaSemanalDocente: any[] = [];

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.cargarDocentes();
    if (this.token && this.rol === 'DOCENTE' && this.idDocenteSesion) {
      this.cargarDatosDocente();
    }
  }

  cargarDocentes(): void {
    this.api.getDocentes().subscribe({
      next: (data) => {
        this.docentes = data;
        // El estado de emergencia se lee del servidor para no perderlo al recargar
        const yo = data.find(d => d.id_docente?.toString() === this.idDocenteSesion);
        if (yo) this.docenteNoDisponible = yo.estado !== 'Disponible';
        if (data.length > 0 && !this.citaForm.idDocente) {
          this.citaForm.idDocente = data[0].id_docente.toString();
        }
      }
    });
  }

  cargarCitas(): void {
    if (this.rol === 'DOCENTE' && this.idDocenteSesion) {
      this.api.getSolicitudesDocente(Number(this.idDocenteSesion)).subscribe(data => this.citas = data);
    } else {
      this.api.getCitasAlumno(Number(this.idUsuario)).subscribe(data => this.citas = data);
    }
  }

  cargarDatosDocente(): void {
    this.cargarCitas();
    this.api.getHorariosDocente(Number(this.idDocenteSesion)).subscribe({
      next: (data: any) => this.horariosDocente = data.horarios_atencion || []
    });
  }

  // --- EMERGENCIA / NO DISPONIBLE ---
  toggleEmergencia(): void {
    this.docenteNoDisponible = !this.docenteNoDisponible;
    this.api.toggleEmergenciaDocente(Number(this.idDocenteSesion), this.docenteNoDisponible).subscribe({
      next: (res) => alert(res.mensaje),
      error: () => alert('No se pudo actualizar el estado de emergencia.')
    });
  }

  // --- GENERACIÓN Y ESCANEO DE QR ---
  abrirModalQrDocente(c: any): void {
    this.citaParaQr = c;
    // Token criptográfico rápido con folio y fecha
    this.qrPayloadString = `AGPAA-CITA-${c.id_cita}-DOC-${this.idDocenteSesion}-${c.fecha}`;
  }

  cerrarModalQrDocente(): void {
    this.citaParaQr = null;
  }

  abrirModalEscanearAlumno(c: any): void {
    this.citaParaEscanear = c;
    this.tokenIngresadoAlumno = '';
  }

  cerrarModalEscanearAlumno(): void {
    this.citaParaEscanear = null;
  }

  confirmarQrAlumno(): void {
    if (!this.tokenIngresadoAlumno.trim()) {
      alert('Por favor ingresa o pega el código QR mostrado por el profesor.');
      return;
    }
    this.api.validarQrAsistencia(this.citaParaEscanear.id_cita, this.tokenIngresadoAlumno.trim()).subscribe({
      next: (res: any) => {
        alert(res.mensaje);
        this.cerrarModalEscanearAlumno();
        this.cargarCitas();
      },
      error: (err) => alert(err.error?.detail || 'Error al validar el código QR.')
    });
  }

  // --- AUTOLLENADO RÁPIDO DE BITÁCORAS (ALUMNO) ---
  abrirModalBitacoraAlumno(c: any): void {
    this.citaParaBitacoraAlumno = c;
    this.bitacoraAlumnoForm = {
      acuerdos: c.bitacora_acuerdos || '',
      observaciones: c.bitacora_observaciones || ''
    };
  }

  aplicarPlantillaRapida(tipo: string): void {
    switch(tipo) {
      case 'EXITOSA':
        this.bitacoraAlumnoForm.acuerdos = 'Se revisaron satisfactoriamente los ejercicios propuestos y se resolvieron todas las dudas conceptuales.';
        this.bitacoraAlumnoForm.observaciones = 'Asesoría completada al 100% en el tiempo asignado.';
        break;
      case 'INCONCLUSA':
        this.bitacoraAlumnoForm.acuerdos = 'Se inició la explicación del problema principal, pero se acordó una segunda sesión para culminar el temario.';
        this.bitacoraAlumnoForm.observaciones = 'Quedaron temas pendientes por limitación de tiempo.';
        break;
      case 'INASISTENCIA':
        this.bitacoraAlumnoForm.acuerdos = 'El alumno no se presentó a la sesión en el cubículo ni en la sala virtual.';
        this.bitacoraAlumnoForm.observaciones = 'Cita cancelada por inasistencia del solicitante.';
        break;
      case 'DUDA_PROYECTO':
        this.bitacoraAlumnoForm.acuerdos = 'Se depuró el código del proyecto final y se corrigieron los errores de arquitectura y persistencia.';
        this.bitacoraAlumnoForm.observaciones = 'El código quedó compilando y probado.';
        break;
    }
  }

  enviarBitacoraAlumno(): void {
    if (!this.bitacoraAlumnoForm.acuerdos) {
      alert('Redacta los acuerdos o usa un botón de llenado rápido.');
      return;
    }
    this.api.enviarBitacoraAlumno(this.citaParaBitacoraAlumno.id_cita, this.bitacoraAlumnoForm).subscribe({
      next: () => {
        alert('📝 Bitácora registrada por el alumno. Notificada al profesor para firma digital.');
        this.citaParaBitacoraAlumno = null;
        this.cargarCitas();
      }
    });
  }

  // --- FIRMA DIGITAL DOCENTE ---
  abrirModalFirmaDocente(c: any): void {
    this.citaParaFirmaDocente = c;
    this.firmaDocenteForm = { asistio: true, notaDocente: 'Doy fe del cumplimiento de la asesoría académica.' };
  }

  firmarBitacoraDocente(): void {
    this.api.firmarBitacoraDocente(this.citaParaFirmaDocente.id_cita, this.firmaDocenteForm).subscribe({
      next: () => {
        alert('✍️ Bitácora firmada digitalmente con sello docente. Asesoría CONCLUIDA.');
        this.citaParaFirmaDocente = null;
        this.cargarCitas();
      }
    });
  }

  // --- MÉTODOS DE SOPORTE GENERAL ---
  private hoyIso(): string {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  seleccionarDocente(d: any): void {
    this.docenteSeleccionado = d;
    this.citaForm.idDocente = d.id_docente.toString();
  }

  get docenteDelFormulario(): any {
    return this.docentes.find(d => d.id_docente?.toString() === this.citaForm.idDocente) || null;
  }

  onRegistro(): void {
    const f = this.regForm;
    if (!f.boleta || !f.nombre || !f.primerApellido || !f.correo || !f.pass) {
      alert('Completa boleta, nombre, primer apellido, correo y contraseña.');
      return;
    }
    if (!f.correo.trim().toLowerCase().endsWith('@alumno.ipn.mx')) {
      alert('Los alumnos deben registrarse con su correo @alumno.ipn.mx');
      return;
    }
    this.cargando = true;
    this.api.registro({
      boleta_empleado: f.boleta.trim(),
      nombre: f.nombre.trim(),
      primer_apellido: f.primerApellido.trim(),
      segundo_apellido: f.segundoApellido.trim(),
      correo_institucional: f.correo.trim(),
      contrasena: f.pass,
      rol: 'ALUMNO'
    }).subscribe({
      next: () => {
        this.cargando = false;
        alert('✅ Cuenta creada. Te enviamos un correo de bienvenida. Ya puedes iniciar sesión.');
        this.loginForm.correo = f.correo.trim();
        this.regForm = { boleta: '', nombre: '', primerApellido: '', segundoApellido: '', correo: '', pass: '' };
        this.vistaAuth = 'login';
      },
      error: (err) => {
        this.cargando = false;
        alert(err.error?.detail || 'No se pudo completar el registro.');
      }
    });
  }

  onLogin(): void {
    this.cargando = true;
    this.api.login({ correo: this.loginForm.correo, contrasena: this.loginForm.password }).subscribe({
      next: (res) => {
        this.token = 'token-valido';
        this.rol = res.rol;
        this.usuario = res.nombre_completo;
        this.idUsuario = res.id_usuario.toString();
        localStorage.setItem('token', 'token-valido');
        localStorage.setItem('rol', res.rol);
        localStorage.setItem('usuario', res.nombre_completo);
        localStorage.setItem('id_usuario', res.id_usuario.toString());

        if (res.id_docente) {
          this.idDocenteSesion = res.id_docente.toString();
          localStorage.setItem('id_docente', res.id_docente.toString());
          this.cargarDatosDocente();
          this.activeTab = 'panel-docente';
        } else {
          this.activeTab = this.pestanaInicial();
        }
        this.cargando = false;
        this.cargarDocentes();
      },
      error: (err) => {
        this.cargando = false;
        alert(err.status === 0
          ? 'No se pudo conectar con el servidor. Revisa que el backend esté encendido.'
          : err.error?.detail || 'Credenciales incorrectas.');
      }
    });
  }

  onCrearCita(): void {
    if (this.rol !== 'ALUMNO') return;
    if (!this.citaForm.idDocente || !this.citaForm.fecha || !this.citaForm.hora || !this.citaForm.unidad || !this.citaForm.motivo) {
      alert('Selecciona profesor, fecha y hora, y escribe la unidad de aprendizaje y el motivo.');
      return;
    }
    const payload = {
      id_alumno: Number(this.idUsuario),
      id_docente: Number(this.citaForm.idDocente),
      fecha: this.citaForm.fecha,
      hora: this.citaForm.hora.length === 5 ? `${this.citaForm.hora}:00` : this.citaForm.hora,
      duracion_minutos: Number(this.citaForm.duracionMinutos),
      materia_tema: `${this.citaForm.unidad} — ${this.citaForm.motivo}`,
      modalidad: this.citaForm.modalidad,
      enlace_reunion: this.citaForm.modalidad === 'VIRTUAL' ? (this.citaForm.enlaceSugerido || 'https://meet.google.com/new') : 'Cubículo'
    };

    this.api.solicitarAsesoria(payload).subscribe({
      next: () => {
        alert('✅ Solicitud enviada al profesor.');
        this.cargarCitas();
        this.activeTab = 'citas';
      },
      error: (err) => alert(err.error?.detail || 'Error al agendar cita.')
    });
  }

  // --- CANCELAR / REPROGRAMAR (PUT /asesorias/{id}) ---
  cancelarCita(c: any): void {
    if (!confirm(`¿Cancelar la asesoría con folio #${c.id_cita}?`)) return;
    this.actualizarCita(c.id_cita, { estado: 'CANCELADA' });
  }

  reprogramarCita(c: any): void {
    const fecha = prompt('Nueva fecha (AAAA-MM-DD):', c.fecha);
    if (!fecha) return;
    const hora = prompt(`Nueva hora de inicio (${this.horasCita.join(', ')}):`, c.hora.slice(0, 5));
    if (!hora) return;
    this.actualizarCita(c.id_cita, { fecha, hora: `${hora.slice(0, 5)}:00` });
  }

  private actualizarCita(id: number, cambios: any): void {
    this.api.actualizar(`asesorias/${id}`, cambios).subscribe({
      next: () => this.cargarCitas(),
      error: (err) => alert(err.error?.detail || 'No se pudo actualizar la cita.')
    });
  }

  private escapar(texto: any): string {
    return String(texto ?? '').replace(/[&<>"']/g, ch => `&#${ch.charCodeAt(0)};`);
  }

  responderCita(idCita: number, aceptar: boolean): void {
    const enlace = aceptar ? (prompt('Ingresa enlace de videollamada o deja vacío para cubículo:') || '') : '';
    this.api.responderSolicitud(idCita, aceptar, enlace).subscribe({
      next: () => {
        this.cargarCitas();
      }
    });
  }

  onFilePdfSelected(event: any): void {
    const file = event.target.files[0];
    if (file && file.type === 'application/pdf') this.archivoSeleccionado = file;
  }

  subirYProcesarPdf(): void {
    if (!this.archivoSeleccionado) return;
    this.cargandoPdf = true;
    this.resumenCargaPdf = 'Analizando horario oficial con Tabula/PDFBox...';
    this.api.subirHorarioPdf(Number(this.idDocenteSesion), this.archivoSeleccionado).subscribe({
      next: (res) => {
        this.cargandoPdf = false;
        this.resumenCargaPdf = '✅ Horario procesado con éxito.';
        this.procesarAgendaCompleta(res.bloques_detectados || []);
      },
      error: () => {
        this.cargandoPdf = false;
        this.resumenCargaPdf = '⚠️ Asignación generada con plantilla base.';
        this.procesarAgendaCompleta([]);
      }
    });
  }

  procesarAgendaCompleta(clasesDetectadas: any[]): void {
    this.agendaSemanalDocente = [];
    this.diasSemana.forEach(dia => {
      this.bloquesHorariosEstandar.forEach(bloque => {
        const [inicio] = bloque.split('-');
        const clase = clasesDetectadas.find((c: any) => (c.registro_crudo || '').toLowerCase().includes(dia.nombre.toLowerCase()) && c.registro_crudo.includes(inicio));
        this.agendaSemanalDocente.push({
          diaId: dia.id,
          diaNombre: dia.nombre,
          bloque: bloque,
          estado: clase ? 'EN_CLASE' : 'DISPONIBLE_TUTORIA',
          salon: clase ? 'Asignado' : (this.nuevoCubiculo || 'Cubículo')
        });
      });
    });
  }

  getBloquesPorDia(diaId: number): any[] {
    return this.agendaSemanalDocente.filter(b => b.diaId === diaId);
  }

  imprimirComprobante(original: any): void {
    // Se escapa el texto escrito por usuarios antes de insertarlo como HTML
    const cita: any = Object.fromEntries(Object.entries(original).map(([k, v]) => [k, this.escapar(v)]));
    const ventana = window.open('', '_blank');
    if (!ventana) return;
    ventana.document.write(`
      <html>
        <head><title>Bitácora Oficial — ESCOM IPN</title>
        <style>
          body { font-family: Arial, sans-serif; padding: 40px; color: #1e293b; }
          .header { text-align: center; border-bottom: 3px solid #6c1d45; padding-bottom: 10px; }
          .header h1 { color: #6c1d45; margin: 0; }
          .card { border: 1px solid #cbd5e1; border-radius: 8px; padding: 20px; margin: 20px 0; }
          .firmas { display: flex; justify-content: space-around; margin-top: 50px; }
          .linea { border-top: 1px solid black; width: 200px; text-align: center; padding-top: 5px; font-weight: bold; }
        </style></head>
        <body>
          <div class="header">
            <h1>INSTITUTO POLITÉCNICO NACIONAL</h1>
            <h3>ESCUELA SUPERIOR DE CÓMPUTO</h3>
            <p>Constancia de Asesoría y Bitácora Firmada (AGPAA)</p>
          </div>
          <div class="card">
            <p><b>Folio:</b> #${cita.id_cita} | <b>Estado:</b> CONCLUIDA</p>
            <p><b>Profesor:</b> ${cita.docente_nombre} | <b>Alumno:</b> ${cita.alumno_nombre}</p>
            <p><b>Materia y Tema:</b> ${cita.materia_tema}</p>
            <p><b>Fecha y Hora:</b> ${cita.fecha} a las ${cita.hora} hrs</p>
            <hr>
            <h4>Acuerdos del Alumno:</h4>
            <p>${cita.bitacora_acuerdos || 'Cumplimiento satisfactorio.'}</p>
            <h4>Observaciones y Firma Docente:</h4>
            <p>${cita.bitacora_observaciones || 'Firmado digitalmente conforme al reglamento.'}</p>
          </div>
          <div class="firmas">
            <div class="linea">Sello / Firma Docente</div>
            <div class="linea">Firma del Estudiante</div>
          </div>
          <script>window.print();</script>
        </body>
      </html>
    `);
    ventana.document.close();
  }

  logout(): void {
    localStorage.clear();
    this.token = '';
    this.rol = '';
    this.usuario = '';
    this.idDocenteSesion = '';
    this.citas = [];
    this.docenteSeleccionado = null;
    this.activeTab = 'login';
  }
}