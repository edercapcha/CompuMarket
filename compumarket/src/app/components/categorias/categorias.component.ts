import { Component, OnInit } from '@angular/core';
import { CategoriaService } from '../../services/categoria.service';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { MySwal as Swal } from '../../shared/swal-config';
import { ProductoService } from '../../services/producto.service';
import { LoginService } from '../../services/login.service';
import { Router } from '@angular/router';
import { CarritoService } from '../../services/carrito.service';

declare var bootstrap: any;

@Component({
  selector: 'app-categorias',
  //standalone: true,
  //imports: [],
  templateUrl: './categorias.component.html',
  styleUrl: './categorias.component.css'
})
export class CategoriasComponent implements OnInit{

  public sesionIniciada: boolean = false;
  public rolUsuario: number | null = null; // Variable para almacenar el rol

  listaCategoria : any[] = [];
  formCategoria : FormGroup;
  title : any
  nameBoton : any
  id !: number 

  constructor( 
    private _categoriaService : CategoriaService, 
    private _productoService: ProductoService,
    private _loginService : LoginService,
    private route: Router,
    private _carritoService: CarritoService
  )
  {
    this.formCategoria = new FormGroup({
      nomCategoria : new FormControl(null, [
        Validators.required, 
        Validators.pattern(/^[a-zA-Z][a-zA-Z0-9 ]*$/)
      ]),
      descripcion : new FormControl(null, [Validators.required])        
    })
  }

  ngOnInit(): void {
    this.obtenerCategorias();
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
    this.formCategoria = new FormGroup({
      nomCategoria : new FormControl(null, [
        Validators.required, 
        Validators.pattern(/^[a-zA-Z][a-zA-Z0-9 ]*$/)
      ]),
      descripcion : new FormControl(null, [Validators.required])        
    })
  }
	
  obtenerCategorias(){
		this._categoriaService.listaCategorias()
    .subscribe( (data: any) => {
      this.listaCategoria = data.categorias;
      console.log(this.listaCategoria);
    }, (error) =>
    console.error('Error al consumir la Api,', error));
  }

  
  

  registrarCategoria(formulario : any) : void{
    if(this.formCategoria.valid){
      this._categoriaService.generarCategoria(formulario).subscribe(
        response => {
          this.cerrarModal();
          this.obtenerCategorias();
          this.resetForm();
          console.log('Categoria registrada ', response)
        }
       )
    }
  }

  crearCategoria(nameBtn : any){
    if(this.formCategoria.valid){
      if(nameBtn == "Guardar"){
        this.alertaRegistro();
      }else{
        //ediatr
        this.alertaModificar();
      }
    }
  }

  eliminarCategoriaConVerificacion(id: number) {
    // Primero consultamos el conteo de productos asociados a la categoría
    
    this._productoService.obtenerCountProdPorIdCat(id).subscribe(
      (data: any) => {
        const count = data.contador ? data.contador : 0;  // Suponiendo que el contador es el primer elemento
  
        if (count > 0) {
          // Si el conteo es mayor que 0, mostramos el mensaje de error
          Swal.fire({
            title: 'No se puede eliminar',
            text: 'Esta categoría tiene productos asociados. No se puede eliminar.',
            icon: 'error',
            confirmButtonText: 'Cerrar'
          });
        } else {
          // Si el conteo es 0, continuamos con la eliminación de la categoría
          this.eliminarCategoria(id);
        }
      },
      (error) => {
        console.error('Error al obtener el contador de productos', error);
      }
    );
  }

  eliminarCategoria(id : number){
    Swal.fire({
      title: '¿Estas seguro de eliminar la categoria?',
      icon: 'error',
      showCancelButton: true,
      confirmButtonText: 'Si, eliminar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if(result.isConfirmed){
        this._categoriaService.eliminarCategoria(id)
        .subscribe( (data) => {
          console.log("Categoria eliminada ", data)
          //this.listaCategoria = this.listaCategoria.filter(item => item.id !== id);
          this.obtenerCategorias();
        }, error => {
          console.error('Error en la eliminacion de la categoria', error);
        });

        this.alertaExitosa("eliminado");

      }
    });
  }

  cerrarModal(){
    const modalElement = document.getElementById('modalCategoria');
    const modal = bootstrap.Modal.getInstance(modalElement);
    modal.hide();
  }

  resetForm(){
    this.formCategoria.reset();      
  }

  titulo( titulo: any, id: any ){
    this.title = `${titulo} categoria`
    titulo == "Crear" ? this.nameBoton = "Guardar" : this.nameBoton = "Modificar"
    if( id != null ){
      this.id = id
      this.obtenerCategoriaPorId(id);
    }
  }

  obtenerCategoriaPorId(id : any){
    let form = this.formCategoria
    this._categoriaService.obtenerCategoriaPorId(id)
    .subscribe( (data : any) => {
      form.controls['nomCategoria'].setValue(data.categorias.nomCategoria)
      form.controls['descripcion'].setValue(data.categorias.descripcion)        
    } )
  }

  editarCategoria(id: number, formulario: any): void{
    if(this.formCategoria.valid){
      this._categoriaService.editarCategoria(id, formulario).subscribe(
        response => {
          this.cerrarModal();
          this.obtenerCategorias();
          this.resetForm();
          console.log('Categoria modificada ', response)
        }, error => {
          console.error('Error al modificar una categoria', error);
        }
       )
    }
  }

  alertaExitosa( titulo : any ){
    Swal.fire({
      position: "top-end",
      icon: "success",
      title: "Categoría "+titulo,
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
      title: '¿Estas seguro de modificar la categoria?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Si, modificar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if(result.isConfirmed){
        this.editarCategoria(this.id, this.formCategoria.value);
        this.alertaExitosa("modificado");
      }
    })
  }

  alertaRegistro(){
    Swal.fire({
      title: '¿Estas seguro de registrar la categoria?',
      icon: 'success',
      showCancelButton: true,
      confirmButtonText: 'Si, confirmar',
      cancelButtonText: 'Cancelar'
    }).then((result) => {
      if(result.isConfirmed){
        this.registrarCategoria(this.formCategoria.value);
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
