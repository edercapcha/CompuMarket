import { HTTP_INTERCEPTORS, HttpClientModule } from '@angular/common/http';
import { NgModule } from '@angular/core';
import { AppComponent } from './app.component';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ProductosComponent } from './components/productos/productos.component';
import { CategoriasComponent } from './components/categorias/categorias.component';
import { RouterModule } from '@angular/router';  // Importar RouterModule
import { routes } from './app.routes';  // Importar las rutas
import { TiendaComponent } from './components/tienda/tienda.component';
import { HeaderComponent } from './shared/header/header.component';
import { CarritoListarComponent } from './components/carrito/carrito-listar/carrito-listar.component';
import { LoginComponent } from './components/auth/login/login.component';
import { AuthInterceptor } from './components/helpers/auth.interceptor';
import { PedidosComponent } from './components/pedidos/pedidos.component';
import { HighchartsChartModule } from 'highcharts-angular';
import { EstadisticasComponent } from './components/estadisticas/estadisticas.component';
import { PedidosuserComponent } from './components/pedidosuser/pedidosuser.component';
import { NosotrosComponent } from './components/nosotros/nosotros.component';
import { MarcasComponent } from './components/marcas/marcas.component';
import { ProveedoresComponent } from './components/proveedores/proveedores.component';
import { DashboardInteligenciaComponent } from './components/dashboard-inteligencia/dashboard-inteligencia.component';
import { DataTablesModule } from 'angular-datatables';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';

import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatSortModule } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button'; // para botones si quieres estilo material
//import { EstadisticaService } from './services/estadistica.service';
import { UsuariosComponent } from './components/usuarios/usuarios.component';




@NgModule({
  declarations: [
    AppComponent,
    ProductosComponent,
    CategoriasComponent,
    TiendaComponent,
    HeaderComponent,
    CarritoListarComponent,
    LoginComponent,
    PedidosComponent,
    EstadisticasComponent,
    PedidosuserComponent,
    NosotrosComponent,
    MarcasComponent,
    ProveedoresComponent,
    UsuariosComponent,
    DashboardInteligenciaComponent
    
    
  ],
  imports: [
    BrowserModule,
    RouterModule.forRoot(routes), // Configurar RouterModule con las rutas
    HttpClientModule,
    ReactiveFormsModule, //activa el formulario de registros
    FormsModule, //para ngModel
    HighchartsChartModule,
    DataTablesModule, //datatables
    BrowserAnimationsModule, //material
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatButtonModule
    
],

  providers: [
    {
      provide : HTTP_INTERCEPTORS, useClass : AuthInterceptor, multi : true
    },
    provideAnimationsAsync()
  ],
  
  //providers: [EstadisticaService],
  bootstrap: [AppComponent]
})
export class AppModule { }