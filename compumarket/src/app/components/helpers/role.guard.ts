import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivate, Router } from '@angular/router';
import { LoginService } from '../../services/login.service';

@Injectable({
  providedIn: 'root'
})
export class RoleGuard implements CanActivate {

  constructor(
    private _loginService: LoginService,
    private router: Router
  ) {}

  canActivate(route: ActivatedRouteSnapshot): boolean {
    const token = localStorage.getItem('token');
    const rol = this._loginService.getRolUsuario();
    const rolesPermitidos: number[] = route.data['roles'];

    if (!token) {
        this.router.navigate(['login']);
        return false;
    }

    if (!rolesPermitidos.includes(rol!)) {
      if (rol === 3) this.router.navigate(['tienda']);
      else if (rol === 2) this.router.navigate(['pedidos']);
      else if (rol === 1) this.router.navigate(['productos']);
      return false;
    }

    return true;
  }
}