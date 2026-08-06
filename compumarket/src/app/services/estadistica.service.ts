import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

/*
interface Top10Response {
  fecha: string;
  datos: any[];  // Aquí puedes especificar más detalles de la estructura de cada producto si quieres
  mensaje: string;
  status: string;
}
  */

@Injectable({
  providedIn: 'root'
})
export class EstadisticaService {

  private apiUrl = 'http://localhost:8090/api/estadisticas';

  constructor(private http: HttpClient) { }

  
  listaTop10ProdCant(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/top10ProdCant`);
  }

  listaTop10ProdCantMesAnio(mes: number, anio: number): Observable<any> {
    return this.http.get<any[]>(`${this.apiUrl}/top10ProdCant/${mes}/${anio}`);
  }

  listaTop10CatCant(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/top10CatCant`);
  }

  listaTop10CatCantMesAnio(mes: number, anio: number): Observable<any> {
    return this.http.get<any[]>(`${this.apiUrl}/top10CatCant/${mes}/${anio}`);
  }

  listaPctVentasCat(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/PctVentasCat`); //pie
  }

  listaPctVentasCatMesAnio(mes: number, anio: number): Observable<any> {
    return this.http.get<any[]>(`${this.apiUrl}/PctVentasCat/${mes}/${anio}`);
  }

  listaTop10UsuarioCompradores(mes: number, anio: number): Observable<any> {
    return this.http.get<any[]>(`${this.apiUrl}/top10compradores/${mes}/${anio}`);
  }

  // Obtener total general
  obtenerTotalPedidos(): Observable<any> {
    return this.http.get(`${this.apiUrl}/totalPedidos`);
  }

  // Obtener total por mes y año
  obtenerTotalPedidosPorMesAnio(mes: number, anio: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/totalPedidos/${mes}/${anio}`);
  }


  // Obtener total costo
  obtenerTotalCosto(): Observable<any> {
    return this.http.get(`${this.apiUrl}/totalCosto`);
  }

  obtenerTotalCostoPorMesAnio(mes: number, anio: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/totalCosto/${mes}/${anio}`);
  }

  // Obtener ganancia
  obtenerGanancia(): Observable<any> {
    return this.http.get(`${this.apiUrl}/ganancia`);
  }

  obtenerGananciaPorMesAnio(mes: number, anio: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/ganancia/${mes}/${anio}`);
  }

  listarAniosDisponibles(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/anios-disponibles`);
  }

  listarMesesPorAnio(anio: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/meses-disponibles/${anio}`);
  }
  
}
