import { Component, OnInit } from '@angular/core';
import { FormControl, FormGroup, Validators, AbstractControl } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import Swal from 'sweetalert2';
import { LoginService } from '../../../services/login.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent implements OnInit{

  static soloCompumarket(control: AbstractControl) {
    const email = control.value;
    if (email && !email.toLowerCase().includes('@compumarket')) {
      return { dominioRequerido: true };
    }
    return null;
  }

  usuario: any[] = []
  formLogin: FormGroup

  constructor(
    private _loginService : LoginService,
    private route: Router
  ){
    this.formLogin = new FormGroup({
      email: new FormControl(null, [Validators.required, Validators.email, LoginComponent.soloCompumarket]),
      password: new FormControl(null, [Validators.required])
    })
  }

  ngOnInit(): void {
    this.initForm()
  }

  initForm(){
    this.formLogin = new FormGroup({
      email: new FormControl(null, [Validators.required, Validators.email, LoginComponent.soloCompumarket]),
      password: new FormControl(null, [Validators.required])
    })
  }


  login(){
    if(this.formLogin.valid){
      console.log("Acceso", this.formLogin.valid)
      this._loginService.ingresar(this.formLogin.value)
      .subscribe({
        next: (respuesta) => {
          console.log("Se inicio sesion", respuesta)
          this.route.navigate(['productos'])
        },
        error: (err:HttpErrorResponse) =>{
          console.error("Error al inicia sesion" , err)
          this.alertError()
        }
      })
    }
  }

  alertError(){
    Swal.fire({
      position: "top-end",
      icon: "error",
      title: "Correo o contraseña incorrecta",
      showConfirmButton: false,
      timer: 1500,
    });
    this.formLogin.reset();
  }

}
