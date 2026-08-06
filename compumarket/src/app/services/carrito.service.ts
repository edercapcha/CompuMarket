import { Injectable } from '@angular/core';
import { Carrito } from '../core/modelo/carrito';

@Injectable({
  providedIn: 'root'
})
export class CarritoService {
  private listCarrito: Carrito[] = [];
  private listaCarrito: any[] = [];
  
  getCarrito(){
    this.obtenerSession();
    return this.listCarrito;
  }

  agregar(producto: any, cantidad: number = 1){
    this.obtenerSession();
    //si el elemento del carrito es igual al producto que viene comparando en base a su id
    //si no exite retorna -1
    console.log(producto);
    const index = this.listCarrito.findIndex(item => item.producto.idProducto == producto.idProducto);

    if(index == -1){
      const item = new Carrito(producto, cantidad);
      //agregar a la lista
      this.listCarrito.push(item);
    }else{
      this.actualizar(index, this.listCarrito[index].cantidad + cantidad);
    }
    this.guardarSession();
  }

  actualizar(index: number, cantidad: number){
      if(index >= 0 && index < this.listCarrito.length){
        this.listCarrito[index].cantidad = cantidad;
        this.guardarSession();
      }
  }

  cantidad(){
    this.obtenerSession();
    return this.listCarrito.length;
  }

  total(){
    const total = this.listCarrito.reduce((sum, item) =>
      sum + (item.producto.precio * item.cantidad), 0
     );
    return total;
  }

  eliminar(index: number){
    if(index >= 0 && index < this.listCarrito.length){
      this.listCarrito.splice(index, 1);
      this.guardarSession();
    }
  }

  guardarSession(){
    localStorage.setItem('carrito', JSON.stringify(this.listCarrito));
  }

  obtenerSession(){
    this.listCarrito = [];

    if(typeof window != 'undefined' && window.localStorage){
      const carrito = localStorage.getItem('carrito');
      if(carrito != null){
        this.listCarrito = JSON.parse(carrito);
      }
    }
  }
  
  clearCarrito() {
    this.listCarrito = []; // Vaciar el array en memoria
    this.listaCarrito = []; // Vaciar el array de listaCarrito(pedidos);
    if (typeof window != 'undefined' && window.localStorage) {
      localStorage.removeItem('carrito'); // Eliminar el carrito del localStorage
      localStorage.removeItem('pedido');
    }
  }

  
  
  
}
