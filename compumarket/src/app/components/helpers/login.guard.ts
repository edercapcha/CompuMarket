import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';
import { LoginService } from '../../services/login.service';

@Injectable({
  providedIn: 'root'
})
export class LoginGuard implements CanActivate {

  constructor(
    private _loginService: LoginService,
    private router: Router
  ) {}

  canActivate(): boolean {
    const token = localStorage.getItem('token');
    const rol = this._loginService.getRolUsuario();

    if (token) {
      if (rol === 3) {
        this.router.navigate(['tienda']);
      } else {
        // admin o trabajador con sesión activa → cerrar sesión y dejar entrar
        this._loginService.logout();
        return true;
      }
      return false;
    }

    return true;
  }
}