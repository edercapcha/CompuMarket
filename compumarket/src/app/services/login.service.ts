import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { map } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LoginService {

  private login : string = 'http://localhost:8090/login';

  constructor(
    private http: HttpClient
  ) { }

  ingresar( request : any ){
    return this.http.post(`${this.login}`, request, {
      observe : 'response'
    }).pipe(map( ( response : HttpResponse<any>) => {
      /*
      const body = response.body;
      const headers = response.headers;
      const bearerToken = headers.get('Authorization');
      const token = bearerToken ? bearerToken.replace('Bearer ', '') : null;
      */
      const body = response.body;
      const token = body?.token;
      const usuario = body?.usuario;


      if( token ){
        //localStorage.setItem('token', token);
        localStorage.setItem('token', token); // Guardamos el token en localStorage
        localStorage.setItem('tokenTiempo', Date.now().toString()); // Guardamos el tiempo de inicio de sesión
        if (usuario) {
          localStorage.setItem('usuario', JSON.stringify(usuario)); // Guardamos los datos del usuario en localStorage
        }
      }else{
        console.error('Error al autentificarse');
      }
      return body;
    }))
  }

  getRolUsuario(): number | null {
    const usuarioString = localStorage.getItem('usuario');
    if (usuarioString) {
      const usuario = JSON.parse(usuarioString);
      return usuario.rol;
    }
    return null;
  }

  token(){
    return localStorage.getItem('token')
  }

  /*
  logout(){
    localStorage.removeItem('token')
  }
  */

  // Método para hacer logout
  logout() {
    if (typeof window != 'undefined' && window.localStorage) {
      localStorage.removeItem('token');   // Eliminar el token del localStorage
      localStorage.removeItem('usuario'); // Eliminar los datos del usuario del localStorage
      localStorage.removeItem('tokenTiempo');
    }
  }

  getEmailUsuario(): string | null {
    const usuarioString = localStorage.getItem('usuario');
    if (usuarioString) {
      const usuario = JSON.parse(usuarioString);
      return usuario.email; // ajusta el campo si se llama diferente
    }
    return null;
  }


}
