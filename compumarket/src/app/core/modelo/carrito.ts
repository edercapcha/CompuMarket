export class Carrito {
    producto: any; //aqui tendria que ir la clase Producto
    cantidad: number; 

    constructor(producto: any, cantidad: number = 1) {  // También aquí cambiamos el tipo a 'any'
        this.producto = producto;
        this.cantidad = cantidad;
    }
}
