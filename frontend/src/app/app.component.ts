import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { QRCodeComponent } from 'angularx-qrcode';
import { jsPDF } from 'jspdf';
import { ApiService } from './services/api.service';
import { MapaComponent } from './components/mapa/mapa.component';
import { AdminComponent } from './components/admin/admin.component';
import { MiHorarioComponent } from './components/mi-horario/mi-horario.component';
import { ArchivosCitaComponent } from './components/archivos-cita/archivos-cita.component';
import { MiPerfilComponent } from './components/mi-perfil/mi-perfil.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MapaComponent,
    QRCodeComponent,
    AdminComponent,
    MiHorarioComponent,
    ArchivosCitaComponent,
    MiPerfilComponent
  ],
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
    duracionMinutos: 90,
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
  cargando = false;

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

  toggleEmergencia(): void {
    this.docenteNoDisponible = !this.docenteNoDisponible;
    this.api.toggleEmergenciaDocente(Number(this.idDocenteSesion), this.docenteNoDisponible).subscribe({
      next: (res) => alert(res.mensaje),
      error: () => alert('No se pudo actualizar el estado de emergencia.')
    });
  }

  abrirModalQrDocente(c: any): void {
    this.citaParaQr = c;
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

  abrirModalBitacoraAlumno(c: any): void {
    this.citaParaBitacoraAlumno = c;
    this.bitacoraAlumnoForm = {
      acuerdos: c.bitacora_acuerdos || '',
      observaciones: c.bitacora_observaciones || ''
    };
  }

  aplicarPlantillaRapida(tipo: string): void {
    switch (tipo) {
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

  descargarConstanciaPdf(cita: any): void {
    const doc = new jsPDF({
      orientation: 'portrait',
      unit: 'mm',
      format: 'a4'
    });

    const margenIzq = 20;
    let y = 20;

    doc.setFillColor(108, 29, 69);
    doc.rect(0, 0, 210, 32, 'F');

    doc.setTextColor(255, 255, 255);
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(14);
    doc.text('INSTITUTO POLITÉCNICO NACIONAL', margenIzq, 13);

    doc.setFont('helvetica', 'normal');
    doc.setFontSize(10);
    doc.text('ESCUELA SUPERIOR DE CÓMPUTO — AGPAA', margenIzq, 21);
    doc.text('Constancia Oficial de Asesoría y Bitácora', margenIzq, 27);

    y = 44;
    doc.setTextColor(30, 41, 59);
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(12);
    const estadoTexto = cita.estado || 'CONCLUIDA';
    doc.text(`Folio: #${cita.id_cita ?? ''}    |    Estado: ${estadoTexto}`, margenIzq, y);

    y += 6;
    doc.setDrawColor(180, 180, 180);
    doc.line(margenIzq, y, 190, y);

    y += 10;
    doc.setFontSize(11);

    const lugarTexto = `${cita.modalidad || 'Presencial'} — ${cita.cubiculo || 'Cubículo'}`;
    const fechaHoraTexto = `${cita.fecha || ''} (${cita.hora || ''} hrs)`;
    const duracionTexto = `${cita.duracion_minutos || 90} minutos`;

    const agregarCampo = (etiqueta: string, valor: any) => {
      doc.setFont('helvetica', 'bold');
      doc.text(`${etiqueta}:`, margenIzq, y);
      doc.setFont('helvetica', 'normal');
      const textoLineas = doc.splitTextToSize(String(valor ?? 'N/A'), 125);
      doc.text(textoLineas, margenIzq + 45, y);
      y += Math.max(textoLineas.length * 6, 8);
    };

    agregarCampo('Materia / Tema', cita.materia_tema);
    agregarCampo('Profesor', cita.docente_nombre);
    agregarCampo('Alumno', cita.alumno_nombre);
    agregarCampo('Fecha y hora', fechaHoraTexto);
    agregarCampo('Duración', duracionTexto);
    agregarCampo('Modalidad / Lugar', lugarTexto);

    y += 4;
    doc.setFont('helvetica', 'bold');
    doc.text('Acuerdos y Temas Abordados:', margenIzq, y);
    y += 6;
    doc.setFont('helvetica', 'normal');
    const acuerdosLineas = doc.splitTextToSize(
      cita.bitacora_acuerdos || 'Cumplimiento satisfactorio.',
      170
    );
    doc.text(acuerdosLineas, margenIzq, y);
    y += acuerdosLineas.length * 6 + 6;

    doc.setFont('helvetica', 'bold');
    doc.text('Observaciones y Validación Docente:', margenIzq, y);
    y += 6;
    doc.setFont('helvetica', 'normal');
    const obsLineas = doc.splitTextToSize(
      cita.bitacora_observaciones || 'Firmado digitalmente conforme al reglamento.',
      170
    );
    doc.text(obsLineas, margenIzq, y);
    y += obsLineas.length * 6 + 18;

    if (y > 245) {
      doc.addPage();
      y = 35;
    }

    doc.setDrawColor(50, 50, 50);
    doc.line(25, y, 95, y);
    doc.line(115, y, 185, y);

    y += 5;
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(9);
    doc.text('Sello / Firma Docente', 60, y, { align: 'center' });
    doc.text('Firma del Estudiante', 150, y, { align: 'center' });

    y += 12;
    doc.setFont('helvetica', 'normal');
    doc.setFontSize(8);
    doc.setTextColor(100, 116, 139);
    doc.text(`Documento PDF generado por AGPAA · ${new Date().toLocaleString('es-MX')}`, margenIzq, y);

    const folioArchivo = cita.id_cita ?? 'constancia';
    doc.save(`constancia-asesoria-folio-${folioArchivo}.pdf`);
  }

  imprimirComprobante(original: any): void {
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