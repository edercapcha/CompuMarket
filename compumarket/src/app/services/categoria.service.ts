import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';
import { throwError } from 'rxjs/internal/observable/throwError';
import { catchError } from 'rxjs/internal/operators/catchError';

@Injectable({
  providedIn: 'root'
})
export class CategoriaService {

  private apiUrl = 'http://localhost:8090/api/categorias';
  //private apiUrl = 'http://localhost:8080/api/feigncategorias';

  constructor(private http: HttpClient) { }

  
  listaCategorias(): Observable<any[]>{
      return this.http.get<any[]>(this.apiUrl);
  }
      
  generarCategoria(request: any): Observable<any[]>{
    return this.http.post<any[]>(this.apiUrl, request);
  }

  eliminarCategoria(id : number): Observable<any[]>{
    return this.http.delete<any[]>(`${this.apiUrl}/${id}`);
  }

  obtenerCategoriaPorId(id : number): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/${id}`);
  }

  editarCategoria(id : number, request: any): Observable<any[]>{
    return this.http.put<any[]>(`${this.apiUrl}/${id}`, request);
  }

  


}
