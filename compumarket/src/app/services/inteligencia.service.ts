import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root'
})
export class InteligenciaService {

  private apiUrl = 'http://localhost:8090/api/inteligencia';

  constructor(private http: HttpClient) { }

  productosSinVentas(): Observable<any>{
    return this.http.get<any>(`${this.apiUrl}/productos-sin-ventas`);
  }

  productosBajoStock(): Observable<any>{
    return this.http.get<any>(`${this.apiUrl}/productos-bajo-stock`);
  }

  productosBajaRotacion(): Observable<any>{
    return this.http.get<any>(`${this.apiUrl}/productos-baja-rotacion`);
  }

  resumenIA(): Observable<any>{
    return this.http.get<any>(`${this.apiUrl}/resumen`);
  }

  obtenerAnalisisIA(): Observable<any>{
    return this.http.get<any>(`${this.apiUrl}/analisis`);
  }

  obtenerAnalisisOpenAI(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/analisis-openai`);
  }

  obtenerAnalisisOpenAI2(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/analisis-openai2`);
  }
  
}
