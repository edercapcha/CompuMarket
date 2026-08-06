import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';
import { throwError } from 'rxjs/internal/observable/throwError';
import { catchError } from 'rxjs/internal/operators/catchError';

@Injectable({
  providedIn: 'root'
})
export class ProductoService {

  private apiUrl = 'http://localhost:8090/api/productos';
  private apiUrlIA = 'http://localhost:8090/api/inteligencia';
  //private apiUrl = 'http://localhost:8080/api/feignproductos';

  constructor(private http: HttpClient) { }

  listaProductos(): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/usp`);
  }
    
    
  listaProductosPorIdCategoria(id : number): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/categoria/${id}`);
  }

  generarProducto(request: any): Observable<any[]>{
    return this.http.post<any[]>(this.apiUrl, request);
  }

  eliminarProducto(id : number): Observable<any[]>{
    return this.http.delete<any[]>(`${this.apiUrl}/${id}`);
  }

  obtenerProductoPorId(id : number): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/${id}`);
  }

  editarProducto(id : number, request: any): Observable<any[]>{
    return this.http.put<any[]>(`${this.apiUrl}/${id}`, request);
  }

  obtenerCountProdPorIdCat(id: number): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/count/${id}`);
  }

  obtenerCountProdPorIdMarca(id: number): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/countMarca/${id}`);
  }

  obtenerCountProdPorIdProveedor(id: number): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/countProveedor/${id}`);
  }

  obtenerCountProdPorIdUsuario(id: number): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/countUsuario/${id}`);
  }



  generarDescripcion(data: any) {
    return this.http.post<{ descripcion: string }>(
      `${this.apiUrlIA}/generar-descripcion`,
      data
    );
  }

  generarDescripcionOpenAI(data: any) {
    return this.http.post<{ descripcion: string }>(
      `${this.apiUrlIA}/generar-descripcionOpenAI`,
      data
    );
  }




}
