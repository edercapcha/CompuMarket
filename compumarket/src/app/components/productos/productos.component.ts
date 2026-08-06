import { Component, OnInit, ViewChild, AfterViewInit } from '@angular/core';
import { ProductoService } from '../../services/producto.service';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { MySwal as Swal } from '../../shared/swal-config';

import { CategoriaService } from '../../services/categoria.service';
import { LoginService } from '../../services/login.service';
import { Router } from '@angular/router';
import { CarritoService } from '../../services/carrito.service';
import { MarcaService } from '../../services/marca.service';
import { ProveedorService } from '../../services/proveedor.service';

import { MatTableDataSource } from '@angular/material/table';
import { MatPaginator } from '@angular/material/paginator';
import { MatSort } from '@angular/material/sort';

//declare var $: any;
declare var bootstrap: any;

@Component({
  selector: 'app-productos',
  templateUrl: './productos.component.html',
  styleUrls: ['./productos.component.css']
})
export class ProductosComponent implements OnInit, AfterViewInit {

  public sesionIniciada: boolean = false;
  public rolUsuario: number | null = null;

  listaMarca: any[] = [];
  listaCategoria: any[] = [];
  listaProveedor: any[] = [];

  formProducto: FormGroup;
  title: any;
  nameBoton: any;
  id!: number;
  imagenError: boolean = false;

  // Angular Material Table
  displayedColumns: string[] = ['index','producto','marca','precio','categoria','stock','acciones'];
  dataSource = new MatTableDataSource<any>([]);

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  constructor(
    private _productoService: ProductoService,
    private _marcaService: MarcaService,
    private _categoriaService: CategoriaService,
    private _proveedorService: ProveedorService,
    private _loginService: LoginService,
    private route: Router,
    private _carritoService: CarritoService
  ) {
    this.formProducto = new FormGroup({
      nomProducto: new FormControl(null, [Validators.required, Validators.pattern(/^[a-zA-ZáéíóúÁÉÍÓÚñÑ][a-zA-ZáéíóúÁÉÍÓÚñÑ0-9 .""]*$/)]),
      descripcion: new FormControl(null, [Validators.required]),
      precio: new FormControl(null, [Validators.required, Validators.pattern(/^\d+(\.\d+)?$/)]),
      stock: new FormControl(0, [Validators.required, Validators.min(0)]),
      rutaImagen: new FormControl(null, [Validators.required]),
      idMarca: new FormControl('', [Validators.required]),
      idCategoria: new FormControl('', [Validators.required]),
      idProveedor: new FormControl('', [Validators.required])
    });
  }

  ngOnInit(): void {
    this.sesionIniciada = localStorage.getItem('token') !== null;
    if (this.sesionIniciada) {
      this.rolUsuario = this._loginService.getRolUsuario();
    }
    this.obtenerDatosIniciales();
  }

  ngAfterViewInit() {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;
  }

  obtenerDatosIniciales() {
    this._productoService.listaProductos().subscribe(
      (data: any) => {
        this.dataSource.data = data.productos;
      },
      error => console.error('Error al obtener productos', error)
    );

    this._marcaService.listaMarcas().subscribe(
      (data: any) => this.listaMarca = data.marcas,
      error => console.error('Error marcas', error)
    );

    this._categoriaService.listaCategorias().subscribe(
      (data: any) => this.listaCategoria = data.categorias,
      error => console.error('Error categorias', error)
    );

    this._proveedorService.listaProveedores().subscribe(
      (data: any) => this.listaProveedor = data.proveedores,
      error => console.error('Error proveedores', error)
    );
  }

  // FILTRO DE TABLA
  aplicarFiltro(event: Event) {
    const filterValue = (event.target as HTMLInputElement).value;
    this.dataSource.filter = filterValue.trim().toLowerCase();
    if (this.dataSource.paginator) this.dataSource.paginator.firstPage();
  }

  titulo(titulo: string, id: any) {
    this.title = `${titulo} producto`;
    this.nameBoton = titulo === 'Crear' ? 'Guardar' : 'Modificar';
    if (id != null) {
      this.id = id;
      this.obtenerProductoPorId(id);
    }
  }

  cerrarModal() {
    const modalElement = document.getElementById('modalProducto');
    const modal = bootstrap.Modal.getInstance(modalElement);
    modal.hide();
  }

  resetForm() {
    this.formProducto.reset({ stock: 0 });
  }

  crearProducto(nameBtn: string) {
    if (!this.formProducto.valid) return;

    if (nameBtn === 'Guardar') this.alertaRegistro();
    else this.alertaModificar();
  }

  registrarProducto(formulario: any) {
    this._productoService.generarProducto(formulario).subscribe(
      (res) => {
        this.cerrarModal();
        this.resetForm();
        this.refrescarTabla();
        Swal.fire({ position: 'top-end', icon: 'success', title: 'Producto registrado', showConfirmButton: false, timer: 1500 });
      }
    );
  }

  editarProducto(id: number, formulario: any) {
    this._productoService.editarProducto(id, formulario).subscribe(
      (res) => {
        this.cerrarModal();
        this.resetForm();
        this.refrescarTabla();
        Swal.fire({ position: 'top-end', icon: 'success', title: 'Producto modificado', showConfirmButton: false, timer: 1500 });
      }
    );
  }

  eliminarProducto(id: number) {
    Swal.fire({
      title: '¿Estas seguro de eliminar el producto?',
      icon: 'error',
      showCancelButton: true,
      confirmButtonText: 'Si, eliminar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this._productoService.eliminarProducto(id).subscribe(() => {
          this.refrescarTabla();
          Swal.fire({ position: 'top-end', icon: 'success', title: 'Producto eliminado', showConfirmButton: false, timer: 1500 });
        });
      }
    });
  }

  refrescarTabla() {
    this._productoService.listaProductos().subscribe((data: any) => {
      this.dataSource.data = data.productos;
    });
  }

  obtenerProductoPorId(id: number) {
    this._productoService.obtenerProductoPorId(id).subscribe((data: any) => {
      this.formProducto.patchValue({
        nomProducto: data.productos.nomProducto,
        descripcion: data.productos.descripcion,
        precio: data.productos.precio,
        stock: data.productos.stock,
        rutaImagen: data.productos.rutaImagen,
        idMarca: data.productos.idMarca,
        idCategoria: data.productos.idCategoria,
        idProveedor: data.productos.idProveedor
      });
    });
  }

  alertaRegistro() {
    Swal.fire({
      title: '¿Estas seguro de registrar el producto?',
      icon: 'success',
      showCancelButton: true,
      confirmButtonText: 'Si, confirmar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) this.registrarProducto(this.formProducto.value);
    });
  }

  alertaModificar() {
    Swal.fire({
      title: '¿Estas seguro de modificar el producto?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Si, modificar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) this.editarProducto(this.id, this.formProducto.value);
    });
  }

  logout() {
    Swal.fire({
      title: '¿Estas seguro de cerrar sesión?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Si',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if (result.isConfirmed) {
        this._carritoService.clearCarrito();
        this._loginService.logout();
        this.route.navigate(['login']);
      }
    });
  }

  cerrarBoton(){
      this.resetForm();
      this.cerrarModal();
    }
  
  //ollama
  generarDescripcionIA() {

    const nombre = this.formProducto.get('nomProducto')?.value;
    const idCategoria = this.formProducto.get('idCategoria')?.value;

    if (!nombre || !idCategoria) {
      Swal.fire('Debe ingresar nombre y seleccionar categoría');
      return;
    }

    const categoriaSeleccionada = this.listaCategoria.find(
      cat => cat.idCategoria == idCategoria
    );

    const data = {
      nombreProducto: nombre,
      categoria: categoriaSeleccionada?.nomCategoria
    };

    Swal.fire({
      title: 'Generando descripción...',
      allowOutsideClick: false,
      didOpen: () => Swal.showLoading()
    });

    this._productoService.generarDescripcion(data).subscribe({
      next: (response) => {

        this.formProducto.patchValue({
          descripcion: response.descripcion
        });

        Swal.close();
      },
      error: () => {
        Swal.fire('Error generando descripción');
      }
    });
  }

  //openai
  generarDescripcionIAOpenAI() {

    const nombre = this.formProducto.get('nomProducto')?.value;
    const idCategoria = this.formProducto.get('idCategoria')?.value;

    if (!nombre || !idCategoria) {
      Swal.fire('Debe ingresar nombre y seleccionar categoría');
      return;
    }

    const categoriaSeleccionada = this.listaCategoria.find(
      cat => cat.idCategoria == idCategoria
    );

    const data = {
      nombreProducto: nombre,
      categoria: categoriaSeleccionada?.nomCategoria
    };

    Swal.fire({
      title: 'Generando descripción con OpenAI...',
      allowOutsideClick: false,
      didOpen: () => Swal.showLoading()
    });

    this._productoService.generarDescripcionOpenAI(data).subscribe({
      next: (response) => {

        this.formProducto.patchValue({
          descripcion: response.descripcion
        });

        Swal.close();
      },
      error: () => {
        Swal.fire('Error generando descripción con OpenAI');
      }
    });
  }


      

}