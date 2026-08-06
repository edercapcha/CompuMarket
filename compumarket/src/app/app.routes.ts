import { Routes } from '@angular/router';

//export const routes: Routes = [];

import { CategoriasComponent } from './components/categorias/categorias.component';
import { ProductosComponent } from './components/productos/productos.component';
import { TiendaComponent } from './components/tienda/tienda.component';
import { CarritoListarComponent } from './components/carrito/carrito-listar/carrito-listar.component';
import { LoginComponent } from './components/auth/login/login.component';
import { AuthGuard } from './components/helpers/auth.guard';
import { PedidosComponent } from './components/pedidos/pedidos.component';
import { EstadisticasComponent } from './components/estadisticas/estadisticas.component';
import { PedidosuserComponent } from './components/pedidosuser/pedidosuser.component';
import { NosotrosComponent } from './components/nosotros/nosotros.component';
import { MarcasComponent } from './components/marcas/marcas.component';
import { ProveedoresComponent } from './components/proveedores/proveedores.component';
import { UsuariosComponent } from './components/usuarios/usuarios.component';
import { DashboardInteligenciaComponent } from './components/dashboard-inteligencia/dashboard-inteligencia.component';
import { RoleGuard } from './components/helpers/role.guard';
import { LoginGuard } from './components/helpers/login.guard';



// rutas de la aplicación
export const routes: Routes = [

    //Login
    { path: 'login', component: LoginComponent, canActivate: [LoginGuard] },

    // Públicas - sin guard, cualquiera puede ver
    { path: 'tienda',   component: TiendaComponent },
    { path: 'nosotros', component: NosotrosComponent },

    //Solo rol 1 (Admin)
    { path: 'categorias', component: CategoriasComponent, canActivate: [RoleGuard], data: { roles: [1] } },
    { path: 'marcas', component: MarcasComponent, canActivate: [RoleGuard], data: { roles: [1] }},
    { path: 'productos', component: ProductosComponent, canActivate: [RoleGuard], data: { roles: [1] } },
    { path: 'proveedores', component: ProveedoresComponent, canActivate: [RoleGuard], data: { roles: [1] } },
    { path: 'usuarios', component: UsuariosComponent, canActivate: [RoleGuard], data: { roles: [1] } },
    { path: 'estadisticas', component: EstadisticasComponent, canActivate: [RoleGuard], data: { roles: [1] } },
    { path: 'inteligencia', component: DashboardInteligenciaComponent, canActivate: [RoleGuard], data: { roles: [1] } },
    
    //Rol 1 y 2 (Admin y Trabajador)
    { path: 'pedidos', component: PedidosComponent, canActivate: [RoleGuard], data: { roles: [1, 2] } },
    

    //Solo rol 3 (Cliente)
    { path: 'historial', component: PedidosuserComponent, canActivate: [RoleGuard], data: { roles: [3] } },
    { path: 'carrito', component: CarritoListarComponent, canActivate: [RoleGuard], data: { roles: [3] }},
    
    //Por defecto
    { path: '', redirectTo: '/tienda', pathMatch: 'full' },  // Redirige por defecto a /login
    { path: '**', redirectTo: '/tienda' } // Cualquier otra ruta redirige al login
 
  ];
