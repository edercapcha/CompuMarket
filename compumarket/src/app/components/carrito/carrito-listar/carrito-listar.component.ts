import { Component, inject, OnInit } from '@angular/core';
import { CarritoService } from '../../../services/carrito.service';
import { Carrito } from '../../../core/modelo/carrito';
import { MySwal as Swal } from '../../../shared/swal-config';
import { PedidoService } from '../../../services/pedido.service';
import { Router } from '@angular/router';
import { LoginService } from '../../../services/login.service';

@Component({
  selector: 'app-carrito-listar',
  //standalone: true,
  //imports: [],
  templateUrl: './carrito-listar.component.html',
  styleUrl: './carrito-listar.component.css'
})
export class CarritoListarComponent implements OnInit{
  public carritoService = inject(CarritoService);

  public pedidoService = inject(PedidoService);

  listCarrito: Carrito[] = [];

  private listaCarrito: any[] = []; //lista a recuperar del localStorage
  private usuario: any = {};

  // ============ ESTADO DEL MODAL DE PAGO ============
  mostrarModalPago = false;
  paso: 'metodo' | 'subMetodo' | 'detalle' = 'metodo';
  metodoFinal: 'YAPE' | 'PLIN' | 'TARJETA' | null = null;

  bancos = ['Interbank', 'BBVA', 'Scotiabank'];
  bancoPlin: string | null = null;
  celular = '';
  codigoAprobacion = '';

  numeroTarjeta = '';
  mesAno = '';
  cvv = '';
  nombreTarjeta = '';
  apellidoTarjeta = '';
  emailTarjeta = '';
  // ===================================================

  constructor(
    private route: Router, 
    private _loginService: LoginService
  ){}

  ngOnInit(): void {
    this.getListCarrito();
  }

  getListCarrito(){
    this.listCarrito = this.carritoService.getCarrito();
  }

  eliminarItem(index: number){
    this.carritoService.eliminar(index);
    this.getListCarrito();
  }

  actualizar(item: Carrito, index: number){
    this.carritoService.actualizar(index, item.cantidad);
  }

  onKeyDown(event: any){
    event.preventDefault();
  }

  // ============ FLUJO DEL MODAL DE PAGO ============

  procesarPedido(): void {
    // Reinicia el estado cada vez que se abre el modal
    this.paso = 'metodo';
    this.metodoFinal = null;
    this.bancoPlin = null;
    this.celular = '';
    this.codigoAprobacion = '';
    this.numeroTarjeta = '';
    this.mesAno = '';
    this.cvv = '';
    this.nombreTarjeta = '';
    this.apellidoTarjeta = '';
    this.emailTarjeta = '';

    this.mostrarModalPago = true;
  }

  cerrarModalPago(): void {
    this.mostrarModalPago = false;
  }

  seleccionarMetodoPrincipal(metodo: 'YAPE_PLIN' | 'TARJETA'): void {
    if (metodo === 'TARJETA') {
      this.metodoFinal = 'TARJETA';
      this.paso = 'detalle';
    } else {
      this.paso = 'subMetodo';
    }
  }

  seleccionarSubMetodo(metodo: 'YAPE' | 'PLIN'): void {
    this.metodoFinal = metodo;
    this.paso = 'detalle';
  }

  volverPaso(): void {
    if (this.paso === 'detalle' && this.metodoFinal !== 'TARJETA') {
      this.paso = 'subMetodo';
    } else {
      this.paso = 'metodo';
    }
  }

  textoBotonConfirmar(): string {
    switch (this.metodoFinal) {
      case 'PLIN': return 'Plinear';
      case 'YAPE': return 'Yapear';
      case 'TARJETA': return 'Pagar';
      default: return 'Pagar';
    }
  }

  confirmarPago(): void {
    // Validaciones mínimas (esto es solo una simulación, no procesa pagos reales)
    if (this.metodoFinal === 'PLIN' && (!this.celular || !this.bancoPlin)) {
      Swal.fire('Faltan datos', 'Ingresa tu celular y selecciona un banco', 'warning');
      return;
    }
    if (this.metodoFinal === 'YAPE' && (!this.celular || !this.codigoAprobacion)) {
      Swal.fire('Faltan datos', 'Ingresa tu celular y el código de aprobación', 'warning');
      return;
    }
    if (this.metodoFinal === 'TARJETA' && (!this.numeroTarjeta || !this.mesAno || !this.cvv)) {
      Swal.fire('Faltan datos', 'Completa los datos de la tarjeta', 'warning');
      return;
    }

    this.mostrarModalPago = false;

    const metodo = this.metodoFinal as string;
    this.procesarConPago(metodo);
  }

  // ===================================================

  procesarConPago(metodo: string): void {
    // Obtener carrito del localStorage
    const carrito = localStorage.getItem('carrito');
    if (carrito) {
      this.listaCarrito = JSON.parse(carrito);
    }

    // Obtener usuario
    const usuario = localStorage.getItem('usuario');
    let user: any = {};
    if (usuario) {
      user = JSON.parse(usuario);
    }

    if (this.listaCarrito.length === 0) {
      Swal.fire({
        icon: 'warning',
        title: 'Carrito vacío',
        text: 'Por favor, agrega productos al carrito antes de procesar el pedido.'
      });
      return;
    }

    // Crear DTO que espera el backend
    const pedidoDTO = {
      idUsuario: user['id'],
      carrito: this.listaCarrito.map(item => ({
        idProducto: item.producto.idProducto,
        cantidad: item.cantidad,
        precio: item.producto.precio
      }))
    };

    console.log('Pedido que se enviará carrito-listar:', pedidoDTO);

    // Enviar al servicio
    this.pedidoService.agregarPedido(pedidoDTO).subscribe({
     next: (respuesta: any) => {
        console.log("RESPUESTA PEDIDO:", respuesta);
        const idPedido = respuesta.pedido.idPedido;
        this.registrarPago(idPedido, metodo);
      },
      
      error: (error) => {
        if (error.status === 401) {
          this._loginService.logout();
          this.route.navigate(['tienda']);
          return;
        }
        Swal.fire({
          icon: 'error',
          title: 'Error al procesar el pedido',
          text: 'Hubo un error al procesar tu pedido, por favor intenta nuevamente.'
        });
        console.error(error);
      }
    });
  }

  registrarPago(idPedido: number, metodo: string): void {

  this.pedidoService.registrarPago(idPedido, metodo).subscribe({

    next: () => {

      Swal.fire({
        icon: 'success',
        title: 'Compra exitosa',
        text: 'Tu pedido fue registrado correctamente, revise su historial de compras para que pueda verificar su comprobante'
      });

      localStorage.removeItem('carrito');
      this.listaCarrito = [];

      this.route.navigate(['/tienda']);
    },

    error: (error) => {
      if (error.status === 401) {
        this.route.navigate(['tienda']);
        return;
      }
      Swal.fire('Error', 'El pago no se registró', 'error');
      console.error(error);
    }

  });
}

  

}