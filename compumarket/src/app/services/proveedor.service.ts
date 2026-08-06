import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root'
})
export class ProveedorService {

  private apiUrl = 'http://localhost:8090/api/proveedores';

  constructor(private http: HttpClient) { }

    listaProveedores(): Observable<any[]>{
      return this.http.get<any[]>(this.apiUrl);
    }
        
    generarProveedor(request: any): Observable<any[]>{
      return this.http.post<any[]>(this.apiUrl, request);
    }
  
    eliminarProveedor(id : number): Observable<any[]>{
      return this.http.delete<any[]>(`${this.apiUrl}/${id}`);
    }
  
    obtenerProveedorPorId(id : number): Observable<any[]>{
      return this.http.get<any[]>(`${this.apiUrl}/${id}`);
    }
  
    editarProveedor(id : number, request: any): Observable<any[]>{
      return this.http.put<any[]>(`${this.apiUrl}/${id}`, request);
    }

}
