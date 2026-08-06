import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { ProductosComponent } from "./components/productos/productos.component";
import { filter } from 'rxjs';
import { LoginService } from './services/login.service';

@Component({
  selector: 'app-root',
  //standalone: true,
  //imports: [RouterOutlet, ProductosComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  title = 'compumarket';
  mostrarHeader: boolean = false;
  estabaEnTienda: boolean = false;

  // Variables para el sidebar admin
  esModoAdmin: boolean = false;
  sidebarExpandido: boolean = false;

  constructor(
    private router: Router,
    private activatedRoute: ActivatedRoute,
    private _loginService: LoginService
  ) {}

  ngOnInit() {
    this.router.events.subscribe(() => {
      this.mostrarHeader = !this.router.url.includes('/login');

      // Detecta si el usuario logueado es admin o trabajador
      const rol = this._loginService.getRolUsuario();
      this.esModoAdmin = rol === 1 || rol === 2;
    });

    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd)
      )
      .subscribe((event) => {
        console.log('Ruta actual:', event.urlAfterRedirects);

        /*
        if (event.urlAfterRedirects.includes('/tienda')) {
          this.cargarWatson();
          this.estabaEnTienda = true;
        } else {
          if (this.estabaEnTienda) {
            this.eliminarWatson();
            this.estabaEnTienda = false;
          }
        }
        */
      });
  }

  // Recibe el evento del header cuando el sidebar cambia
  onSidebarCambiado(abierto: boolean) {
    this.sidebarExpandido = abierto;
  }

  cargarWatson() {
    const sesionIniciada = !!localStorage.getItem('usuario');

    if (!sesionIniciada) {
      console.log('No hay sesión iniciada. No se carga Watson.');
      return;
    }

    if (!document.getElementById('watson-script')) {
      console.log('Cargando Watson...');
      (window as any).watsonAssistantChatOptions = {
        integrationID: "cafc6385-5f34-4947-9154-1dc23d137aff",
        region: "au-syd",
        serviceInstanceID: "1f749653-c4a5-4234-8a70-5f2e28732828",
        onLoad: async (instance: any) => { await instance.render(); }
      };

      setTimeout(() => {
        const t = document.createElement('script');
        t.src = "https://web-chat.global.assistant.watson.appdomain.cloud/versions/"
                + ((window as any).watsonAssistantChatOptions.clientVersion || 'latest')
                + "/WatsonAssistantChatEntry.js";
        t.id = 'watson-script';
        document.head.appendChild(t);
      });
    }
  }

  eliminarWatson() {
    console.log('Eliminando Watson y recargando página...');
    const script = document.getElementById('watson-script');
    if (script) script.remove();

    const watsonIframe = document.querySelector('iframe[src*="watson"]');
    if (watsonIframe) watsonIframe.remove();

    delete (window as any).watsonAssistantChatOptions;
    window.location.reload();
  }
}
