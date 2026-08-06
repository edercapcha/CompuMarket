import { Component, OnInit } from '@angular/core';
import { ProductoService } from '../../services/producto.service';
import { LoginService } from '../../services/login.service';
import { Router } from '@angular/router';
import { CarritoService } from '../../services/carrito.service';
import { MarcaService } from '../../services/marca.service';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { MySwal as Swal } from '../../shared/swal-config';

declare var bootstrap: any;

@Component({
  selector: 'app-marcas',
  //standalone: true,
  //imports: [],
  templateUrl: './marcas.component.html',
  styleUrl: './marcas.component.css'
})
export class MarcasComponent implements OnInit{
  
  public sesionIniciada: boolean = false;
    public rolUsuario: number | null = null; // Variable para almacenar el rol
  
    listaMarca : any[] = [];
    formMarca : FormGroup;
    title : any
    nameBoton : any
    id !: number 
  
    constructor( 
      private _marcaService : MarcaService,
      private _productoService: ProductoService,
      private _loginService : LoginService,
      private route: Router,
      private _carritoService: CarritoService
    )
    {
      this.formMarca = new FormGroup({
        nomMarca : new FormControl(null, [
          Validators.required, 
          Validators.pattern(/^[a-zA-Z][a-zA-Z0-9 ]*$/)
        ])
               
      })
    }
  
    ngOnInit(): void {
      this.obtenerMarcas();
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
      this.formMarca = new FormGroup({
        nomMarca : new FormControl(null, [
          Validators.required, 
          Validators.pattern(/^[a-zA-Z][a-zA-Z0-9 ]*$/)
        ])      
      })
    }
    
    obtenerMarcas(){
      this._marcaService.listaMarcas()
      .subscribe( (data: any) => {
        this.listaMarca = data.marcas;
        console.log(this.listaMarca);
      }, (error) =>
      console.error('Error al consumir la Api,', error));
    }
  
    
    
  
    registrarMarca(formulario : any) : void{
      if(this.formMarca.valid){
        this._marcaService.generarMarca(formulario).subscribe(
          response => {
            this.cerrarModal();
            this.obtenerMarcas();
            this.resetForm();
            console.log('Marca registrada ', response)
          }
         )
      }
    }
  
    crearMarca(nameBtn : any){
      if(this.formMarca.valid){
        if(nameBtn == "Guardar"){
          this.alertaRegistro();
        }else{
          //ediatr
          this.alertaModificar();
        }
      }
    }
  
    eliminarMarcaConVerificacion(id: number) {
      // Primero consultamos el conteo de productos asociados a la categoría
      
      this._productoService.obtenerCountProdPorIdMarca(id).subscribe(
      (data: any) => {
      const count = data.contador ? data.contador : 0;  // Suponiendo que el contador es el primer elemento
        
          if (count > 0) {
            // Si el conteo es mayor que 0, mostramos el mensaje de error
            Swal.fire({
              title: 'No se puede eliminar',
              text: 'Esta marca tiene productos asociados. No se puede eliminar.',
              icon: 'error',
              confirmButtonText: 'Cerrar'
            });
          } else {
            // Si el conteo es 0, continuamos con la eliminación de la categoría
            this.eliminarMarca(id);
          }
      },
        (error) => {
          console.error('Error al obtener el contador de productos', error);
      }
      );
    }
  
    eliminarMarca(id : number){
      Swal.fire({
        title: '¿Estas seguro de eliminar la marca?',
        icon: 'error',
        showCancelButton: true,
        confirmButtonText: 'Si, eliminar',
        cancelButtonText: 'Cancelar'
      }).then((result) => {
        if(result.isConfirmed){
          this._marcaService.eliminarMarca(id)
          .subscribe( (data) => {
            console.log("Marca eliminada ", data)
            //this.listaMarca = this.listaMarca.filter(item => item.id !== id);
            this.obtenerMarcas();
          }, error => {
            console.error('Error en la eliminacion de la marca', error);
          });
  
          this.alertaExitosa("eliminado");
  
        }
      });
    }
  
    cerrarModal(){
      const modalElement = document.getElementById('modalMarca');
      const modal = bootstrap.Modal.getInstance(modalElement);
      modal.hide();
    }
  
    resetForm(){
      this.formMarca.reset();      
    }
  
    titulo( titulo: any, id: any ){
      this.title = `${titulo} marca`
      titulo == "Crear" ? this.nameBoton = "Guardar" : this.nameBoton = "Modificar"
      if( id != null ){
        this.id = id
        this.obtenerMarcaPorId(id);
      }
    }
  
    obtenerMarcaPorId(id : any){
      let form = this.formMarca
      this._marcaService.obtenerMarcaPorId(id)
      .subscribe( (data : any) => {
        form.controls['nomMarca'].setValue(data.marcas.nomMarca)      
      } )
    }
  
    editarMarca(id: number, formulario: any): void{
      if(this.formMarca.valid){
        this._marcaService.editarMarca(id, formulario).subscribe(
          response => {
            this.cerrarModal();
            this.obtenerMarcas();
            this.resetForm();
            console.log('Marca modificada ', response)
          }, error => {
            console.error('Error al modificar una marca', error);
          }
         )
      }
    }
  
    alertaExitosa( titulo : any ){
      Swal.fire({
        position: "top-end",
        icon: "success",
        title: "Marca "+titulo,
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
        title: '¿Estas seguro de modificar la marca?',
        icon: 'question',
        showCancelButton: true,
        confirmButtonText: 'Si, modificar',
        cancelButtonText: 'Cancelar'
      }).then((result) => {
        if(result.isConfirmed){
          this.editarMarca(this.id, this.formMarca.value);
          this.alertaExitosa("modificado");
        }
      })
    }
  
    alertaRegistro(){
      Swal.fire({
        title: '¿Estas seguro de registrar la marca?',
        icon: 'success',
        showCancelButton: true,
        confirmButtonText: 'Si, confirmar',
        cancelButtonText: 'Cancelar'
      }).then((result) => {
        if(result.isConfirmed){
          this.registrarMarca(this.formMarca.value);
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

}
