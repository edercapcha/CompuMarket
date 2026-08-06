import { Component, inject, OnInit, OnDestroy, Output, EventEmitter  } from '@angular/core';
import { CarritoService } from '../../services/carrito.service';
import { LoginService } from '../../services/login.service';
import { Router } from '@angular/router';
import { MySwal as Swal } from '../../shared/swal-config';

@Component({
  selector: 'app-header',
  //standalone: true,
  //imports: [],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent implements OnInit, OnDestroy {

  @Output() sidebarCambiado = new EventEmitter<boolean>();
  public sidebarAbierto: boolean = false;

  public sesionIniciada: boolean = false;
  public rolUsuario: number | null = null;

  public carritoService = inject(CarritoService);
  public userName: string = '';

  tiempoRestante: string = '';
  private intervaloSesion: any;

  constructor(
    private _loginService : LoginService,
    private route: Router,
    private _carritoService: CarritoService
  ){}

  ngOnInit() {
    const usuario = localStorage.getItem('usuario');
    if (usuario) {
      try {
        const user = JSON.parse(usuario);
        if (user && user.nombre) this.userName = user.nombre;
      } catch (error) {
        console.error('Error al parsear el JSON del localStorage:', error);
      }
    }

    this.sesionIniciada = localStorage.getItem('token') !== null;
    if (this.sesionIniciada) {
      this.rolUsuario = this._loginService.getRolUsuario();
      this.iniciarContadorSesion();
    }
  }

  ngOnDestroy(): void {
    if (this.intervaloSesion) clearInterval(this.intervaloSesion);
  }

  iniciarContadorSesion() {
    this.intervaloSesion = setInterval(() => {
      const tiempoLogin = localStorage.getItem('tokenTiempo');
      if (!tiempoLogin) return;

      const transcurrido = Math.floor((Date.now() - parseInt(tiempoLogin)) / 1000);
      const restante = 3600 - transcurrido;

      if (restante <= 0) {
        this.tiempoRestante = 'Sesión expirada';
        clearInterval(this.intervaloSesion);
        return;
      }

      const minutos = Math.floor(restante / 60);
      const segundos = restante % 60;
      this.tiempoRestante = `${minutos}:${segundos.toString().padStart(2, '0')}`;

    }, 1000);
  }

  toggleSidebar() {
    this.sidebarAbierto = !this.sidebarAbierto;
    this.sidebarCambiado.emit(this.sidebarAbierto);
  }

  logoutClient() {
    Swal.fire({
      title: '¿Estas seguro de cerrar sesion?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Si',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this._carritoService.clearCarrito();
        this._loginService.logout();
        this.route.navigate(['tienda']).then(() => {
          window.location.reload();
        });
      }
    });
  }

  logoutAdmin() {
    Swal.fire({
      title: '¿Estás seguro de cerrar sesión?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Si',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this._loginService.logout();
        this.route.navigate(['login']);
      }
    });
  }

}
