import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root'
})
export class MarcaService {

  private apiUrl = 'http://localhost:8090/api/marcas';

  constructor(private http: HttpClient) { }

  listaMarcas(): Observable<any[]>{
      return this.http.get<any[]>(this.apiUrl);
  }
      
  generarMarca(request: any): Observable<any[]>{
    return this.http.post<any[]>(this.apiUrl, request);
  }

  eliminarMarca(id : number): Observable<any[]>{
    return this.http.delete<any[]>(`${this.apiUrl}/${id}`);
  }

  obtenerMarcaPorId(id : number): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/${id}`);
  }

  editarMarca(id : number, request: any): Observable<any[]>{
    return this.http.put<any[]>(`${this.apiUrl}/${id}`, request);
  }

}
