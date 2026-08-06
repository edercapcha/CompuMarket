import { Component, OnInit, ViewChild, AfterViewInit } from '@angular/core';
import { UsuarioService } from '../../services/usuario.service';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { LoginService } from '../../services/login.service';
import { Router } from '@angular/router';
import { MySwal as Swal } from '../../shared/swal-config';
import { MatTableDataSource } from '@angular/material/table';
import { MatPaginator } from '@angular/material/paginator';
import { MatSort } from '@angular/material/sort';

declare var bootstrap: any;

@Component({
  selector: 'app-usuarios',
  templateUrl: './usuarios.component.html',
  styleUrl: './usuarios.component.css'
})
export class UsuariosComponent implements OnInit, AfterViewInit {

  public sesionIniciada: boolean = false;
  public rolUsuario: number | null = null;
  public esSuperAdmin: boolean = false;

  formUsuario: FormGroup;
  title: any;
  nameBoton: any;
  id!: number;

  displayedColumns: string[] = ['index', 'nombre', 'apellido', 'email', 'rol', 'estado', 'acciones'];
  dataSource = new MatTableDataSource<any>([]);

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  constructor(
    private _usuarioService: UsuarioService,
    private _loginService: LoginService,
    private route: Router
  ) {
    this.formUsuario = new FormGroup({
      nombre:   new FormControl(null, [Validators.required]),
      apellido: new FormControl(null, [Validators.required]),
      email:    new FormControl(null, [Validators.required, Validators.email]),
      password: new FormControl(null, [Validators.required]),
      id_rol:   new FormControl('',   [Validators.required])
    });
  }

  ngOnInit(): void {
    this.sesionIniciada = localStorage.getItem('token') !== null;
    if (this.sesionIniciada) {
      this.rolUsuario = this._loginService.getRolUsuario();
      const email = this._loginService.getEmailUsuario();
      this.esSuperAdmin = email === 'admin@compumarket.pe';

      if (!this.esSuperAdmin) {
        this.displayedColumns = this.displayedColumns.filter(col => col !== 'acciones');
      }
    }
    this.listarUsuarios();
  }

  ngAfterViewInit() {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;

    //filtro personalizado
    this.dataSource.filterPredicate = (data: any, filter: string) => {
      const rolTexto = data.id_rol == 1 ? 'administrador' : data.id_rol == 2 ? 'trabajador' : 'cliente';
      const estadoTexto = data.estado == 'A' ? 'activo' : 'inactivo';

      const textoCompleto = `
        ${data.nombre} 
        ${data.apellido} 
        ${data.email} 
        ${rolTexto}
        ${estadoTexto}
      `.toLowerCase();

      return textoCompleto.includes(filter.trim().toLowerCase());
    };
  }

  listarUsuarios() {
    this._usuarioService.listarUsuarios().subscribe(
      (data: any) => {
        //console.log(data); // 👈 ver qué llega
        this.dataSource.data = data;
      },
      error => console.error('Error al obtener usuarios', error)
    );
  }

  aplicarFiltro(event: Event) {
    const filterValue = (event.target as HTMLInputElement).value;
    this.dataSource.filter = filterValue.trim().toLowerCase();
    if (this.dataSource.paginator) this.dataSource.paginator.firstPage();
  }

  titulo(titulo: string, usuario: any) {
    this.title = `${titulo} usuario`;
    this.nameBoton = titulo === 'Crear' ? 'Guardar' : 'Modificar';

    if (titulo === 'Crear') {
      // password requerido al crear
      this.formUsuario.get('password')?.setValidators([Validators.required]);
    } else {
      // password opcional al editar
      this.formUsuario.get('password')?.setValidators(null);
    }
    this.formUsuario.get('password')?.updateValueAndValidity();

    if (usuario != null) {
      this.id = usuario.id;
      this.formUsuario.patchValue({
        nombre:   usuario.nombre,
        apellido: usuario.apellido,
        email:    usuario.email,
        password: '',
        id_rol:   usuario.id_rol
      });
    } else {
      this.resetForm();
    }
  }

  cerrarModal() {
    const modalElement = document.getElementById('modalUsuario');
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

  crearUsuario(nameBtn: string) {
    if (!this.formUsuario.valid) return;
    if (nameBtn === 'Guardar') this.alertaRegistro();
    else this.alertaModificar();
  }

  registrarUsuario(formulario: any) {
    this._usuarioService.crearUsuario(formulario).subscribe(
      (res) => {
        this.cerrarModal();
        this.resetForm();
        this.refrescarTabla();
        Swal.fire({ position: 'top-end', icon: 'success', title: 'Usuario registrado', showConfirmButton: false, timer: 1500 });
      }
    );
  }

  editarUsuario(id: number, formulario: any) {
    this._usuarioService.actualizarUsuario(id, formulario).subscribe(
      (res) => {
        this.cerrarModal();
        this.resetForm();
        this.refrescarTabla();
        Swal.fire({ position: 'top-end', icon: 'success', title: 'Usuario modificado', showConfirmButton: false, timer: 1500 });
      }
    );
  }

  eliminarUsuario(id: number) {
    Swal.fire({
      title: '¿Estás seguro de eliminar el usuario?',
      icon: 'error',
      showCancelButton: true,
      confirmButtonText: 'Si, eliminar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this._usuarioService.eliminarUsuario(id).subscribe(() => {
          this.refrescarTabla();
          Swal.fire({ position: 'top-end', icon: 'success', title: 'Usuario eliminado', showConfirmButton: false, timer: 1500 });
        });
      }
    });
  }

  refrescarTabla() {
    this._usuarioService.listarUsuarios().subscribe(
      (data: any) => this.dataSource.data = data
    );
  }

  alertaRegistro() {
    Swal.fire({
      title: '¿Estás seguro de registrar el usuario?',
      icon: 'success',
      showCancelButton: true,
      confirmButtonText: 'Si, confirmar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) this.registrarUsuario(this.formUsuario.value);
    });
  }

  alertaModificar() {
    Swal.fire({
      title: '¿Estás seguro de modificar el usuario?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Si, modificar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) this.editarUsuario(this.id, this.formUsuario.value);
    });
  }
}