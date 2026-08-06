import { Component, inject, OnInit } from '@angular/core';
import { ProductoService } from '../../services/producto.service';
import { CategoriaService } from '../../services/categoria.service';
import { CarritoService } from '../../services/carrito.service';
import { FormControl, FormGroup, Validators, AbstractControl } from '@angular/forms';
import { UsuarioService } from '../../services/usuario.service';
import { MySwal as Swal } from '../../shared/swal-config';
import { LoginService } from '../../services/login.service';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

declare var bootstrap: any;

@Component({
  selector: 'app-tienda',
  templateUrl: './tienda.component.html',
  styleUrls: ['./tienda.component.css']
})
export class TiendaComponent implements OnInit {

  static noCompumarket(control: AbstractControl) {
    const email = control.value;
    if (email && email.toLowerCase().includes('@compumarket')) {
      return { dominioNoPermitido: true };
    }
    return null;
  }

  public sesionIniciada: boolean = false;
  public rolUsuario: number | null = null;

  formUsuario: FormGroup;
  formLogin: FormGroup;
  listaProducto: any[] = [];
  listaCategoria: any[] = [];
  categoriaNombre: string = '';
  carritoService = inject(CarritoService);

  // ── DETALLE PRODUCTO ──
  productoSeleccionado: any = null;

  constructor(
    private _usuarioService: UsuarioService,
    private _productoService: ProductoService,
    private _categoriaService: CategoriaService,
    private _loginService: LoginService,
    private route: Router
  ) {
    this.formUsuario = new FormGroup({
      nombre: new FormControl(null, [Validators.required]),
      apellido: new FormControl(null, [Validators.required]),
      email: new FormControl(null, [Validators.required, Validators.email, TiendaComponent.noCompumarket]),
      password: new FormControl(null, [Validators.required])
    });

    this.formLogin = new FormGroup({
      email: new FormControl(null, [Validators.required, Validators.email, TiendaComponent.noCompumarket]),
      password: new FormControl(null, [Validators.required])
    });
  }

  ngOnInit(): void {
    this.sesionIniciada = localStorage.getItem('token') !== null;
    if (this.sesionIniciada) {
      this.rolUsuario = this._loginService.getRolUsuario();
    }
    this.obtenerCategorias();
    this.obtenerProductos();
  }

  // ── VER DETALLE ──
  verDetalle(producto: any) {
    this.productoSeleccionado = producto;
    const modalEl = document.getElementById('modalDetalle');
    const modal = new bootstrap.Modal(modalEl);
    modal.show();
  }

  cerrarModalDetalle() {
    const modalEl = document.getElementById('modalDetalle');
    const modal = bootstrap.Modal.getInstance(modalEl);
    if (modal) modal.hide();
  }

  agregarDesdeDetalle() {
    if (this.productoSeleccionado && this.productoSeleccionado.stock > 0) {
      this.carritoService.agregar(this.productoSeleccionado);
      Swal.fire({
        icon: 'success',
        title: '¡Agregado al carrito!',
        showConfirmButton: false,
        timer: 1200
      });
    }
  }

  initForm() {
    this.formUsuario = new FormGroup({
      nombre: new FormControl(null, [Validators.required]),
      apellido: new FormControl(null, [Validators.required]),
      email: new FormControl(null, [Validators.required, Validators.email]),
      password: new FormControl(null, [Validators.required])
    });

    this.formLogin = new FormGroup({
      email: new FormControl(null, [Validators.required, Validators.email]),
      password: new FormControl(null, [Validators.required])
    });
  }

  registrarUsuario(): void {
    if (this.formUsuario.valid) {
      this._usuarioService.generarUsuario(this.formUsuario.value).subscribe(
        response => {
          this.cerrarModal();
          this.resetForm();
          Swal.fire({
            icon: 'success',
            title: 'Usuario registrado exitosamente',
            showConfirmButton: false,
            timer: 2000
          });
        },
        error => {
          Swal.fire({
            icon: 'error',
            title: 'Error al registrar el usuario',
            text: 'Inténtalo de nuevo',
          });
        }
      );
    } else {
      this.formUsuario.markAllAsTouched();
    }
  }

  cerrarModal() {
    const modalElement = document.getElementById('modalRegistrarse');
    const modal = bootstrap.Modal.getInstance(modalElement);
    modal.hide();
  }

  resetForm() {
    this.formUsuario.reset();
  }

  cerrarBoton() {
    this.resetForm();
    this.cerrarModal();
  }

  cerrarModalLogin() {
    const modalElement = document.getElementById('modalLogin');
    const modal = bootstrap.Modal.getInstance(modalElement);
    modal.hide();
  }

  resetFormLogin() {
    this.formUsuario.reset();
    this.formLogin.reset();
  }

  cerrarBotonLogin() {
    this.resetFormLogin();
    this.cerrarModalLogin();
  }

  login() {
    if (this.formLogin.valid) {
      this._loginService.ingresar(this.formLogin.value).subscribe({
        next: (respuesta) => {
          this.sesionIniciada = true;
          this.rolUsuario = this._loginService.getRolUsuario();
          this.cerrarModalLogin();
          this.resetFormLogin();
          this.route.navigate(['tienda']).then(() => {
            window.location.reload();
          });
        },
        error: (err: HttpErrorResponse) => {
          this.alertError();
        }
      });
    }
  }

  alertError() {
    Swal.fire({
      position: "top-end",
      icon: "error",
      title: "Correo o contraseña incorrecta",
      showConfirmButton: false,
      timer: 1500,
    });
    this.formLogin.reset();
  }

  obtenerCategorias() {
    this._categoriaService.listaCategorias().subscribe((data: any) => {
      this.listaCategoria = data.categorias;
    }, (error) => console.error('Error al consumir la Api,', error));
  }

  obtenerProductosPorIdCategoria(id: number, nombre: string) {
    this.categoriaNombre = nombre;
    this._productoService.listaProductosPorIdCategoria(id).subscribe(
      (data: any) => {
        if (data.status === 'OK' && data.productos && data.productos.length > 0) {
          this.listaProducto = data.productos;
        } else {
          this.listaProducto = [];
        }
      },
      (error) => {
        this.listaProducto = [];
        console.error('Error al obtener productos:', error);
      }
    );
  }

  obtenerProductos() {
    this._productoService.listaProductos().subscribe((data: any) => {
      this.listaProducto = data.productos;
    }, (error) => console.error('Error al consumir la Api,', error));
  }

  agregarProducto(item: any) {
    this.carritoService.agregar(item);
  }
}