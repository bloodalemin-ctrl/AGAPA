import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  // Local → backend en tu máquina; desplegado → API pública en Render (ajusta si tu servicio se llama distinto)
  private baseUrl = location.hostname === 'localhost'
    ? 'http://localhost:8080/api'
    : 'https://agpaa-api.onrender.com/api';

  constructor(private http: HttpClient) {}

  // --- CRUD genérico (panel de administrador y vistas de gestión) ---
  listar(ruta: string): Observable<any> {
    return this.http.get(`${this.baseUrl}/${ruta}`);
  }

  crear(ruta: string, datos: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/${ruta}`, datos);
  }

  actualizar(ruta: string, datos: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/${ruta}`, datos);
  }

  eliminar(ruta: string): Observable<any> {
    return this.http.delete(`${this.baseUrl}/${ruta}`);
  }

  // --- Archivos ---
  subirArchivo(archivo: File, idUsuario?: number, idCita?: number): Observable<any> {
    const datos = new FormData();
    datos.append('file', archivo);
    const q = [idUsuario ? `idUsuario=${idUsuario}` : '', idCita ? `idCita=${idCita}` : ''].filter(Boolean).join('&');
    return this.http.post(`${this.baseUrl}/archivos${q ? '?' + q : ''}`, datos);
  }

  reemplazarArchivo(id: number, archivo: File): Observable<any> {
    const datos = new FormData();
    datos.append('file', archivo);
    return this.http.put(`${this.baseUrl}/archivos/${id}`, datos);
  }

  urlDescarga(id: number): string {
    return `${this.baseUrl}/archivos/${id}/descargar`;
  }

  login(credenciales: { correo: string; contrasena: string }): Observable<any> {
    return this.http.post(`${this.baseUrl}/auth/login`, credenciales);
  }

  registro(datos: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/usuarios/registro`, datos);
  }

  getDocentes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/docentes`);
  }

  getCitasAlumno(idAlumno: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/asesorias/alumno/${idAlumno}`);
  }

  getSolicitudesDocente(idDocente: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/docentes/${idDocente}/solicitudes`);
  }

  solicitarAsesoria(cita: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/asesorias/solicitar`, cita);
  }

  responderSolicitud(idCita: number, aceptar: boolean, enlaceReunion?: string): Observable<any> {
    return this.http.patch(`${this.baseUrl}/asesorias/${idCita}/responder?aceptar=${aceptar}&enlace=${encodeURIComponent(enlaceReunion || '')}`, {});
  }

  guardarBitacora(idCita: number, bitacora: { acuerdos: string; observaciones: string; asistio: boolean }): Observable<any> {
    return this.http.patch(`${this.baseUrl}/asesorias/${idCita}/concluir-bitacora`, bitacora);
  }

  actualizarCubiculo(idDocente: number, cubiculo: string): Observable<any> {
    return this.http.patch(`${this.baseUrl}/docentes/${idDocente}/actualizar-cubiculo?nuevo_cubiculo=${encodeURIComponent(cubiculo)}`, {});
  }

  getHorariosDocente(idDocente: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/docentes/${idDocente}/horarios-completo`);
  }

  agregarHorario(horario: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/horarios`, horario);
  }

  eliminarHorario(idHorario: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/horarios/${idHorario}`);
  }

  subirHorarioPdf(idDocente: number, archivo: File): Observable<any> {
    const formData = new FormData();
    formData.append('archivo', archivo);
    return this.http.post(`${this.baseUrl}/docentes/${idDocente}/importar-horario-pdf`, formData);
  }
  confirmarAsistencia(idCita: number, rol: string): Observable<any> {
  return this.http.patch(`${this.baseUrl}/asesorias/${idCita}/confirmar-asistencia?rol=${rol}`, {});
}
// En ApiService:
toggleEmergenciaDocente(idDocente: number, noDisponible: boolean): Observable<any> {
  return this.http.patch(`${this.baseUrl}/docentes/${idDocente}/emergencia?noDisponible=${noDisponible}`, {});
}

validarQrAsistencia(idCita: number, tokenQr: string): Observable<any> {
  return this.http.post(`${this.baseUrl}/asesorias/${idCita}/validar-qr`, { token_qr: tokenQr });
}

enviarBitacoraAlumno(idCita: number, payload: { acuerdos: string; observaciones: string }): Observable<any> {
  return this.http.post(`${this.baseUrl}/asesorias/${idCita}/bitacora-alumno`, payload);
}

firmarBitacoraDocente(idCita: number, payload: { asistio: boolean; notaDocente: string }): Observable<any> {
  return this.http.patch(`${this.baseUrl}/asesorias/${idCita}/firmar-bitacora`, payload);
}

}