import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';
import { throwError } from 'rxjs/internal/observable/throwError';
import { catchError } from 'rxjs/internal/operators/catchError';

@Injectable({
  providedIn: 'root'
})
export class PedidoService {

  private apiUrl = 'http://localhost:8090/api/pedidos';
  //private apiUrl = 'http://localhost:8080/api/feignpedidos';

  constructor(private http: HttpClient) { }

  agregarPedido(pedido: any): Observable<any> {
    // Obtener el token JWT desde localStorage
    const token = localStorage.getItem('token');

    // Crear los headers incluyendo Authorization
    const headers = new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    });

    // Solo para debug antes de enviar al backend
    console.log("Pedido que se enviará:", pedido);
    console.log("Token usado:", token);

    // Enviar el pedido al backend
    return this.http.post(this.apiUrl, pedido, { headers });
  }

  
  

  listaHistorialPedidosUsuario(id : number): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/historialusuario/${id}`);
  }

  registrarPago(idPedido: number, metodo: string) {
    return this.http.post(
      `http://localhost:8090/api/pagos?idPedido=${idPedido}&metodo=${metodo}`,
      {}
    );

    

  }

  obtenerComprobante(idPedido: number) {
    return this.http.get(`${this.apiUrl}/comprobante/${idPedido}`);
  }

  

  
    
  /*
  listaPedidos(): Observable<any[]>{
      const token = localStorage.getItem('token'); // Obtener el token almacenado
  
      if (!token) {
        console.error('No hay token, redirigiendo a login...');
        return throwError(() => new Error('No hay token disponible'));
      }
  
      const headers = new HttpHeaders({
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json' // Asegura que el backend acepte la solicitud correctamente
      });
  
      return this.http.get<any[]>(`${this.apiUrl}/usp`, { headers }).pipe(
        catchError(error => {
          console.error('Error al obtener los pedidos:', error);
          return throwError(() => error);
        })
      );
    
  } 
*/

  

  /*
  agregarPedido(request: any): Observable<any[]> {
    return this.http.post<any>(this.apiUrl, request);
  }
  */

  listaPedidos(): Observable<any[]>{
    return this.http.get<any[]>(`${this.apiUrl}/usp`);
  }

  editarPedido(id : number, request: any): Observable<any[]>{
    return this.http.put<any[]>(`${this.apiUrl}/${id}`, request);
  }
}
