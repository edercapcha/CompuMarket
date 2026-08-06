import { Component, OnInit } from '@angular/core';
import { FormControl, FormGroup, Validators, FormsModule } from '@angular/forms';
import { ProveedorService } from '../../services/proveedor.service';
import { ProductoService } from '../../services/producto.service';
import { LoginService } from '../../services/login.service';
import { OrdenCompraService } from '../../services/orden-compra.service';
import { Router } from '@angular/router';
import { CarritoService } from '../../services/carrito.service';
import { MySwal as Swal } from '../../shared/swal-config';

declare var bootstrap: any;

@Component({
  selector: 'app-proveedores',
  //standalone: true,
  //imports: [],
  templateUrl: './proveedores.component.html',
  styleUrl: './proveedores.component.css'
})
export class ProveedoresComponent implements OnInit{
    public sesionIniciada: boolean = false;
    public rolUsuario: number | null = null; // Variable para almacenar el rol
  
    listaProveedor : any[] = [];
    formProveedor : FormGroup;
    title : any
    nameBoton : any
    id !: number 

    //orden de compra
    porcentajeCosto: number = 70;
    listaProductos: any[] = [];
    productosAgregados: any[] = [];
    productoSeleccionado: any = null;
    cantidadAgregar: number = 1;
    costoUnitarioAgregar: number = 0;
    idProveedorSeleccionado: number | null = null;
    condicionPago: string = 'Contado';
    metodoPago: string = 'Transferencia';

  
    constructor( 
      private _proveedorService : ProveedorService, 
      private _productoService: ProductoService,
      private _ordenCompraService: OrdenCompraService,
      private _loginService : LoginService,
      private route: Router,
      private _carritoService: CarritoService
    )
    {
      this.formProveedor = new FormGroup({
        nomProveedor : new FormControl(null, [
          Validators.required, 
          Validators.pattern(/^[a-zA-Z][a-zA-Z0-9 ]*$/)
        ]),
        telefono : new FormControl(null, [Validators.required, Validators.pattern('^9[0-9]{8}$')]),
        correo : new FormControl(null, [Validators.required, Validators.email]),
        direccion : new FormControl(null, [Validators.required])       
      })
    }
  
    ngOnInit(): void {
      this.obtenerProveedores();
      this.initForm();
  
      // Verificar si la sesión está iniciada
      this.sesionIniciada = localStorage.getItem('token') !== null;
      
      if (this.sesionIniciada) {
        // Obtener el rol del usuario desde el servicio
        this.rolUsuario = this._loginService.getRolUsuario();
        console.log('Rol del usuario:', this.rolUsuario);
      }
    }
  
    initForm(){
      this.formProveedor = new FormGroup({
        nomProveedor : new FormControl(null, [
          Validators.required, 
          Validators.pattern(/^[a-zA-Z][a-zA-Z0-9 ]*$/)
        ]),
        telefono : new FormControl(null, [Validators.required, Validators.pattern('^9[0-9]{8}$')]),
        correo : new FormControl(null, [Validators.required, Validators.email]),
        direccion : new FormControl(null, [Validators.required])       
      })
    }
    
    obtenerProveedores(){
      this._proveedorService.listaProveedores()
      .subscribe( (data: any) => {
        this.listaProveedor = data.proveedores;
        console.log(this.listaProveedor);
      }, (error) =>
      console.error('Error al consumir la Api,', error));
    }
  
    
    
  
    registrarProveedor(formulario : any) : void{
      if(this.formProveedor.valid){
        this._proveedorService.generarProveedor(formulario).subscribe(
          response => {
            this.cerrarModal();
            this.obtenerProveedores();
            this.resetForm();
            console.log('Categoria registrada ', response)
          }
         )
      }
    }
  
    crearProveedor(nameBtn : any){
      if(this.formProveedor.valid){
        if(nameBtn == "Guardar"){
          this.alertaRegistro();
        }else{
          //ediatr
          this.alertaModificar();
        }
      }
    }
  
    eliminarProveedorConVerificacion(id: number) {
            
      this._productoService.obtenerCountProdPorIdProveedor(id).subscribe(
        (data: any) => {
          const count = data.contador ? data.contador : 0;  // Suponiendo que el contador es el primer elemento
    
          if (count > 0) {
            // Si el conteo es mayor que 0, mostramos el mensaje de error
            Swal.fire({
              title: 'No se puede eliminar',
              text: 'Este proveedor tiene productos asociados. No se puede eliminar.',
              icon: 'error',
              confirmButtonText: 'Cerrar'
            });
          } else {
            
            this.eliminarProveedor(id);
          }
        },
        (error) => {
          console.error('Error al obtener el contador de productos', error);
        }
      );
    }
  
    eliminarProveedor(id : number){
      Swal.fire({
        title: '¿Estas seguro de eliminar el proveedor?',
        icon: 'error',
        showCancelButton: true,
        confirmButtonText: 'Si, eliminar',
        cancelButtonText: 'Cancelar'
      }).then((result) => {
        if(result.isConfirmed){
          this._proveedorService.eliminarProveedor(id)
          .subscribe( (data) => {
            console.log("Proveedor eliminado ", data)
            //this.listaCategoria = this.listaCategoria.filter(item => item.id !== id);
            this.obtenerProveedores();
          }, error => {
            console.error('Error en la eliminacion del proveedor', error);
          });
  
          this.alertaExitosa("eliminado");
  
        }
      });
    }
  
    cerrarModal(){
      const modalElement = document.getElementById('modalProveedor');
      const modal = bootstrap.Modal.getInstance(modalElement);
      modal.hide();
    }
  
    resetForm(){
      this.formProveedor.reset();      
    }
  
    titulo( titulo: any, id: any ){
      this.title = `${titulo} proveedor`
      titulo == "Crear" ? this.nameBoton = "Guardar" : this.nameBoton = "Modificar"
      if( id != null ){
        this.id = id
        this.obtenerProveedorPorId(id);
      }
    }
  
    obtenerProveedorPorId(id : any){
      let form = this.formProveedor
      this._proveedorService.obtenerProveedorPorId(id)
      .subscribe( (data : any) => {
        form.controls['nomProveedor'].setValue(data.proveedores.nomProveedor)
        form.controls['telefono'].setValue(data.proveedores.telefono)    
        form.controls['correo'].setValue(data.proveedores.correo) 
        form.controls['direccion'].setValue(data.proveedores.direccion) 
      } )
    }
  
    editarProveedor(id: number, formulario: any): void{
      if(this.formProveedor.valid){
        this._proveedorService.editarProveedor(id, formulario).subscribe(
          response => {
            this.cerrarModal();
            this.obtenerProveedores();
            this.resetForm();
            console.log('Proveedor modificado ', response)
          }, error => {
            console.error('Error al modificar un proveedor', error);
          }
         )
      }
    }
  
    alertaExitosa( titulo : any ){
      Swal.fire({
        position: "top-end",
        icon: "success",
        title: "Proveedor "+titulo,
        showConfirmButton: false,
        timer: 1500
      });
    }
  
    cerrarBoton(){
      this.resetForm();
      this.cerrarModal();
    }
  
    alertaModificar(){
      Swal.fire({
        title: '¿Estas seguro de modificar el proveedor?',
        icon: 'question',
        showCancelButton: true,
        confirmButtonText: 'Si, modificar',
        cancelButtonText: 'Cancelar'
      }).then((result) => {
        if(result.isConfirmed){
          this.editarProveedor(this.id, this.formProveedor.value);
          this.alertaExitosa("modificado");
        }
      })
    }
  
    alertaRegistro(){
      Swal.fire({
        title: '¿Estas seguro de registrar el proveedor?',
        icon: 'success',
        showCancelButton: true,
        confirmButtonText: 'Si, confirmar',
        cancelButtonText: 'Cancelar'
      }).then((result) => {
        if(result.isConfirmed){
          this.registrarProveedor(this.formProveedor.value);
          this.alertaExitosa("registrado");
        }
      })
    }
  
    logout(){
      Swal.fire({
        title: '¿Estas seguro de cerrar sesion?',
        icon: 'question',
        showCancelButton: true,
        confirmButtonText: 'Si',
        cancelButtonText: 'Cancelar'
      }).then( (result) =>{
        if(result.isConfirmed){
          this._carritoService.clearCarrito();
          this._loginService.logout()
          this.route.navigate(['login'])
        }
      })
    }

    /**************  ORDEN DE COMPRA ***************/
    abrirModalOrdenCompra() {
      this.obtenerProductos();
      this.resetModalOrdenCompra();
    }

    obtenerProductos() {
      this._productoService.listaProductos().subscribe(
        (data: any) => {
          this.listaProductos = data.productos;
        },
        (error) => {
          console.error('Error al obtener productos', error);
        }
      );
    }

    onProductoChange() {
      this.recalcularCosto();
    }

    recalcularCosto() {
      if (this.productoSeleccionado) {
        this.costoUnitarioAgregar = +(this.productoSeleccionado.precio * (this.porcentajeCosto / 100)).toFixed(2);
      }
    }

    agregarProducto() {
      if (!this.productoSeleccionado) {
        Swal.fire({ icon: 'warning', title: 'Seleccione un producto' });
        return;
      }
      if (this.cantidadAgregar <= 0) {
        Swal.fire({ icon: 'warning', title: 'La cantidad debe ser mayor a 0' });
        return;
      }
      if (this.costoUnitarioAgregar <= 0) {
        Swal.fire({ icon: 'warning', title: 'El costo unitario debe ser mayor a 0' });
        return;
      }

      const item = {
        idProducto: this.productoSeleccionado.idProducto,
        nomProducto: this.productoSeleccionado.nomProducto,
        stock: this.productoSeleccionado.stock,
        precio: this.productoSeleccionado.precio,
        cantidad: this.cantidadAgregar,
        costoUnitario: this.costoUnitarioAgregar,
        subtotal: this.cantidadAgregar * this.costoUnitarioAgregar
      };

      this.productosAgregados.push(item);

      // Resetear campos
      this.productoSeleccionado = null;
      this.cantidadAgregar = 1;
      this.costoUnitarioAgregar = 0;
    }

    eliminarProductoAgregado(index: number) {
      this.productosAgregados.splice(index, 1);
    }

    calcularTotal(): number {
      return this.productosAgregados.reduce((sum, item) => sum + item.subtotal, 0);
    }

    registrarOrdenCompra() {
      if (!this.idProveedorSeleccionado) {
        Swal.fire({ icon: 'warning', title: 'Seleccione un proveedor' });
        return;
      }
      if (this.productosAgregados.length === 0) {
        Swal.fire({ icon: 'warning', title: 'Agregue al menos un producto' });
        return;
      }

      Swal.fire({
        title: '¿Está seguro de registrar la orden de compra?',
        icon: 'question',
        showCancelButton: true,
        confirmButtonText: 'Sí, registrar',
        cancelButtonText: 'Cancelar'
      }).then((result) => {
        if (result.isConfirmed) {
          const request = {
            idProveedor: this.idProveedorSeleccionado,
            condicionPago: this.condicionPago,
            metodoPago: this.metodoPago,
            detalles: this.productosAgregados.map(item => ({
              idProducto: item.idProducto,
              cantidad: item.cantidad,
              costoUnitario: item.costoUnitario
            }))
          };

          this._ordenCompraService.registrarOrdenCompra(request).subscribe(
            (response) => {
              Swal.fire({
                icon: 'success',
                title: 'Orden registrada',
                text: 'La orden de compra se registró correctamente',
                timer: 2000
              });
              this.cerrarModalOrdenCompra();
              this.obtenerProveedores(); // Refrescar lista si es necesario
            },
            (error) => {
              console.error('Error al registrar orden', error);
              Swal.fire({ icon: 'error', title: 'Error', text: 'No se pudo registrar la orden' });
            }
          );
        }
      });
    }

    cerrarModalOrdenCompra() {
      const modalElement = document.getElementById('modalOrdenCompra');
      const modal = bootstrap.Modal.getInstance(modalElement);
      modal.hide();
      this.resetModalOrdenCompra();
    }

    resetModalOrdenCompra() {
      this.productosAgregados = [];
      this.productoSeleccionado = null;
      this.cantidadAgregar = 1;
      this.costoUnitarioAgregar = 0;
      this.porcentajeCosto = 70;  // ← AGREGA ESTA LÍNEA
      this.idProveedorSeleccionado = null;
      this.condicionPago = 'Contado';
      this.metodoPago = 'Transferencia';
    }


}
