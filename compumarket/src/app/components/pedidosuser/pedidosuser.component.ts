import { Component, OnInit } from '@angular/core';
import { PedidoService } from '../../services/pedido.service';
import { Router } from '@angular/router';
import { LoginService } from '../../services/login.service';
import jsPDF from 'jspdf';
import html2canvas from 'html2canvas';

@Component({
  selector: 'app-pedidosuser',
  //standalone: true,
  //imports: [],
  templateUrl: './pedidosuser.component.html',
  styleUrl: './pedidosuser.component.css'
})
export class PedidosuserComponent implements OnInit{

  public sesionIniciada: boolean = false;
  public rolUsuario: number | null = null;

  private intervalo: any; //refrescar pedidos cada cierto tiempo
  listaPedidos: any[] = [];

  constructor(private pedidoService: PedidoService, private route: Router, private _loginService : LoginService)
    { }


  ngOnInit(): void {

      // Verificar si la sesión está iniciada
    this.sesionIniciada = localStorage.getItem('token') !== null;
    
    if (this.sesionIniciada) {
      // Obtener el rol del usuario desde el servicio
      this.rolUsuario = this._loginService.getRolUsuario();
      console.log('Rol del usuario:', this.rolUsuario);
    }

    this.obtenerPedidos();

    // polling cada 5 segundos
    this.intervalo = setInterval(() => {
      //console.log('polling historial...');
      this.obtenerPedidos();
    }, 5000);

  }

  ngOnDestroy(): void {
    if (this.intervalo) clearInterval(this.intervalo);
  }

  obtenerPedidos(){

    const usuario = JSON.parse(localStorage.getItem('usuario')!);
    const idUsuario = usuario.id;

    console.log("ID USUARIO:", idUsuario);//

    this.pedidoService.listaHistorialPedidosUsuario(idUsuario)
    .subscribe({
      next: (data: any) => {

        //console.log("RESPUESTA COMPLETA BACKEND:", data);
        //console.log("DATA.DATOS:", data?.datos);

        this.listaPedidos = [...(data?.datos || [])];

        //console.log("LISTA PEDIDOS FINAL:", this.listaPedidos);
      },
      error: (error) => {
        if (error.status === 401) {
          clearInterval(this.intervalo);
          this._loginService.logout();
          this.route.navigate(['tienda']); // 👈 cliente va a tienda
        }
        console.error("ERROR BACKEND:", error);
      }
    });

    
  }

 

  comprobante: any[] = [];

  verComprobante(idPedido: number) {
    this.pedidoService.obtenerComprobante(idPedido)
      .subscribe((res: any) => {
        this.comprobante = res.data.map((x: any[]) => ({
        numero: x[0],
        fechaComprobante: x[1],
        tipo: x[2],
        idPedido: x[3],
        fechaPedido: x[4],
        total: x[5],
        metodo: x[6],
        nomProducto: x[7],
        cantidad: x[8],
        precio: x[9],
        subtotal: x[10]
      }));

        const modal = new (window as any).bootstrap.Modal(
          document.getElementById('modalComprobante')
        );
        modal.show();
      });
  }

  descargarPDF() {

    const element = document.getElementById('printSection');
    if (!element) return;

    html2canvas(element, {
      scale: 2,
      useCORS: true,
      allowTaint: false
    }).then(canvas => {

      const pdf = new jsPDF('p', 'mm', 'a4');

      const imgData = canvas.toDataURL('image/jpeg', 1.0);

      const pdfWidth = 210;   // A4 ancho real
      const pdfHeight = 297;  // A4 alto real

      const imgWidth = 190;   // margen
      const imgHeight = (canvas.height * imgWidth) / canvas.width;

      let position = 10;
      let heightLeft = imgHeight;

      pdf.addImage(imgData, 'JPEG', 10, position, imgWidth, imgHeight);

      heightLeft -= pdfHeight;

      while (heightLeft > 0) {
        position = heightLeft - imgHeight;
        pdf.addPage();
        pdf.addImage(imgData, 'JPEG', 10, position, imgWidth, imgHeight);
        heightLeft -= pdfHeight;
      }

      pdf.save(`comprobante-${this.comprobante[0]?.numero}.pdf`);

    });

  }

}
