import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root'
})
export class UsuarioService {

  private apiUrl = 'http://localhost:8090/auth/register';
  private apiUsuarios = 'http://localhost:8090/api/usuarios';

  constructor(private http: HttpClient) { }

  //para cliente
  generarUsuario(request: any): Observable<any[]>{
      return this.http.post<any[]>(this.apiUrl, request);
  }

  listarUsuarios(): Observable<any[]>{
    return this.http.get<any[]>(this.apiUsuarios);
  }

  //para usuarios internos
  crearUsuario(request: any): Observable<any>{
    return this.http.post<any>(this.apiUsuarios, request);
  }

  actualizarUsuario(id: number, request: any): Observable<any>{
    return this.http.put<any>(`${this.apiUsuarios}/${id}`, request);
  }

  eliminarUsuario(id: number): Observable<any>{
    return this.http.delete<any>(`${this.apiUsuarios}/${id}`);
  }

}
