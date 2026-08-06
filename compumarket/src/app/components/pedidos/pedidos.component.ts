import { Component, OnInit } from '@angular/core';
import { PedidoService } from '../../services/pedido.service';
import { Router } from '@angular/router';
import Swal from 'sweetalert2';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { LoginService } from '../../services/login.service';
import jsPDF from 'jspdf';
import html2canvas from 'html2canvas';

//declare var $: any; // Declara jQuery para que TypeScript no marque error

@Component({
  selector: 'app-pedidos',
  //standalone: true,
  //imports: [],
  templateUrl: './pedidos.component.html',
  styleUrl: './pedidos.component.css'
})
export class PedidosComponent implements OnInit{

  private intervalo: any; //refrescar pedidos cada cierto tiempo

  public sesionIniciada: boolean = false;
  public rolUsuario: number | null = null; // Variable para almacenar el rol

  private listaCarrito: any[] = []; //lista a recuperar del localStorage
  listaPedidos: any[] = [];
  filteredListaPedidos: any[] = []; // Lista que se muestra en el HTML
  searchTerm: string = ''; // Término de búsqueda vinculado al input

  private usuario: any = {};
  formPedido : FormGroup;
  id !: number 

  constructor(private pedidoService: PedidoService, private route: Router, private _loginService : LoginService)
  {
    this.formPedido = new FormGroup({ 
      estado : new FormControl(null, [Validators.required]) 
    })
  }

  ngOnInit(): void {
    // Recuperar el carrito desde localStorage
    const carrito = localStorage.getItem('carrito');
    if (carrito) {
      this.listaCarrito = JSON.parse(carrito); // Convertirlo de string a array de objetos
    }

    // Recuperar el usuario desde localStorage
    const usuario = localStorage.getItem('usuario');
    if (usuario) {
      this.usuario = JSON.parse(usuario); // Convertirlo de string a objeto
    }

    // Verificar si la sesión está iniciada
    this.sesionIniciada = localStorage.getItem('token') !== null;
    
    if (this.sesionIniciada) {
      // Obtener el rol del usuario desde el servicio
      this.rolUsuario = this._loginService.getRolUsuario();
      console.log('Rol del usuario_:', this.rolUsuario);
    }

    this.obtenerPedidos();
    this.initForm();

    // polling cada 5 segundos
    this.intervalo = setInterval(() => {
      this.obtenerPedidos();
    }, 5000);
    
  }

  initForm(){
    this.formPedido = new FormGroup({ 
      estado : new FormControl(null, [Validators.required]) 
    })
  }

  ngOnDestroy(): void {
    if (this.intervalo) clearInterval(this.intervalo);
  }

  obtenerPedidos(){
    const usuario = JSON.parse(localStorage.getItem('usuario')!);
    const idUsuario = usuario.id;

    console.log("ID USUARIO:", idUsuario);//

    this.pedidoService.listaPedidos()
    .subscribe({
      next: (data: any) => {

        console.log("RESPUESTA COMPLETA BACKEND:", data);
        console.log("DATA.DATOS:", data?.datos);

        this.listaPedidos = data?.datos || [];
        this.filteredListaPedidos = [...this.listaPedidos]; // Inicializamos la lista filtrada
        this.filterPedidos(); // Aplicamos filtro por si ya había algo escrito

        //console.log("LISTA PEDIDOS FINAL:", this.listaPedidos);
      },
      error: (error) => {
        if (error.status === 401) {
          clearInterval(this.intervalo);
          this._loginService.logout();
          this.route.navigate(['login']); // 👈 admin/trabajador va a login
        }
        console.error("ERROR BACKEND:", error);
      }
    });

    
  }

  filterPedidos() {
    const term = this.searchTerm.toLowerCase().trim();
    
    if (!term) {
      this.filteredListaPedidos = [...this.listaPedidos];
      return;
    }

    this.filteredListaPedidos = this.listaPedidos.filter(pedido => {
      // Búsqueda por ID
      const idMatch = pedido.idPedido?.toString().includes(term);
      
      // Búsqueda por Estado (considerando el texto descriptivo)
      const estadoMap: { [key: string]: string } = {
        'P': 'pendiente',
        'A': 'atendido',
        'E': 'enviado'
      };
      const estadoDesc = estadoMap[pedido.estado] || '';
      const estadoMatch = pedido.estado?.toLowerCase().includes(term) || estadoDesc.includes(term);

      // Búsqueda por nombre de producto en los detalles
      const productMatch = pedido.detalles?.some((d: any) => 
        d.nomProducto?.toLowerCase().includes(term)
      );

      // BOLETA
      const boletaMatch = pedido.numeroComprobante
        ?.toLowerCase()
        .includes(term);

      return idMatch || estadoMatch || productMatch || boletaMatch;
    });
  }

  cambiarEstado(id: number, nuevoEstado: string): void {

    const payload = { estado: nuevoEstado };

    this.pedidoService.editarPedido(id, payload)
      .subscribe({
        next: () => {
          this.obtenerPedidos(); // recarga lista
        },
        error: (err) => {
          console.error(err);
        }
      });
  }

  editarEstado(id: number, estado: string): void {
    const payload = { estado };  // Objeto con el nuevo estado
    this.pedidoService.editarPedido(id, payload).subscribe(
      response => {
        this.obtenerPedidos();  // Recargar los pedidos
        this.resetForm();
        this.alertaExitosa("modificado");
        console.log('Estado modificado ', response);
      },
      error => {
        console.error('Error al modificar el estado', error);
      }
    );
  }

  /*
  alertaModificar(){
      Swal.fire({
        title: '¿Estas seguro de modificar el estado?',
        icon: 'question',
        showCancelButton: true,
        confirmButtonText: 'Si, modificar',
        cancelButtonText: 'Cancelar'
      }).then((result) => {
        if(result.isConfirmed){
          this.editarEstado(this.id, this.formPedido.value);
          this.alertaExitosa("modificado");
        }
      })
  }
  */
  alertaExitosa( titulo : any ){
      Swal.fire({
        position: "top-end",
        icon: "success",
        title: "Estado "+titulo,
        showConfirmButton: false,
        timer: 1500
      });
  }

  
    
  
    /*
  editarEstado(id: number, formulario: any): void{
    if(this.formPedido.valid){
      this.pedidoService.editarPedido(id, formulario).subscribe(
        response => {
          //this.cerrarModal();
          this.obtenerPedidos();
          this.resetForm();
          console.log('Estado modificado ', response)
        }, error => {
          console.error('Error al modificar el estado', error);
        }
       )
    }
  }
    */

  resetForm(){
    this.formPedido.reset();      
  }

  procesarPedido(): void {

    if (this.listaCarrito.length === 0) {
      Swal.fire({
        icon: 'warning',
        title: 'Carrito vacío',
        text: 'Por favor, agrega productos antes de procesar el pedido.'
      });
      return;
    }

    // Obtener usuario desde localStorage
    const usuarioStorage = localStorage.getItem('usuario');
    let user: any = {};

    if (usuarioStorage) {
      user = JSON.parse(usuarioStorage);
    }

    // 🔥 NUEVA ESTRUCTURA que tu backend espera
    const pedidoDTO = {
      idUsuario: user.id,
      carrito: this.listaCarrito.map(item => ({
        idProducto: item.producto.idProducto,
        cantidad: item.cantidad,
        precio: item.producto.precio
      }))
    };

    console.log("Pedido que se enviará:", pedidoDTO);

    this.pedidoService.agregarPedido(pedidoDTO).subscribe({
      next: (respuesta) => {
        Swal.fire({
          icon: 'success',
          title: 'Pedido Procesado',
          text: 'Tu pedido ha sido procesado correctamente.'
        });

        localStorage.removeItem('carrito');
        this.listaCarrito = [];
        

        this.route.navigate(['/inicio']);
      },
      error: (error) => {
        console.error(error);
        Swal.fire({
          icon: 'error',
          title: 'Error al procesar el pedido',
          text: 'Hubo un error al procesar tu pedido.'
        });
      }
    });
  }

  ngAfterViewInit(): void {
    // Inicializa DataTables después de que la vista se haya renderizado
    //$('#example1').DataTable();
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

/*
  inicializarDataTable(): void {
    // Destruye la instancia existente de DataTables (si existe)
    if ($.fn.DataTable.isDataTable('#example1')) {
      $('#example1').DataTable().destroy();
    }

    // Inicializa DataTables
    setTimeout(() => {
      $("#example1").DataTable({
        "language": {
          "sProcessing": "Procesando...",
          "sLengthMenu": "_MENU_",
          "sZeroRecords": "No se encontraron resultados",
          "sEmptyTable": "Ningún dato disponible en esta tabla",
          "sInfo": "Mostrando registros del _START_ al _END_ de un total de _TOTAL_ registros",
          "sInfoEmpty": "Mostrando registros del 0 al 0 de un total de 0 registros",
          "sInfoFiltered": "(filtrado de un total de _MAX_ registros)",
          "sSearch": "Buscar:",
          "oAria": {
            "sSortAscending": ": Activar para ordenar la columna de manera ascendente",
            "sSortDescending": ": Activar para ordenar la columna de manera descendente"
          }
        },
        "responsive": true,
        "paging": true,
        "lengthChange": false,
        "searching": true,
        "ordering": true,
        "info": true,
        "autoWidth": false,
        "buttons": ["copy", "csv", "excel", "pdf", "print", "colvis"]
      });
    }, 0);
  }
*/
}
