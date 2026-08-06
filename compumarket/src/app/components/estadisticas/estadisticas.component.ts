import { Component, OnInit } from '@angular/core';
import { EstadisticaService } from '../../services/estadistica.service';
import * as Highcharts from 'highcharts';
import { LoginService } from '../../services/login.service';

(Highcharts as any).setOptions({});

@Component({
  selector: 'app-estadisticas',
  templateUrl: './estadisticas.component.html',
  styleUrls: ['./estadisticas.component.css']
})
export class EstadisticasComponent implements OnInit {

  mes: number = 0;
  anio: number = 0;

  totalVentas: number = 0;
  totalCosto: number = 0;
  ganancia: number = 0;

  aniosDisponibles: number[] = [];
  mesesDisponibles: number[] = [];

  listaTop10Usuarios: any[] = [];

  totalPedidos?: number;
  public sesionIniciada: boolean = false;
  public rolUsuario: number | null = null;

  Highcharts: typeof Highcharts = Highcharts;

  // ── TEMA OSCURO GLOBAL ──
  private aplicarTemaOscuro() {
    Highcharts.setOptions({
      chart: {
        backgroundColor: '#111111',
        style: {
          fontFamily: "'Inter', 'Roboto', sans-serif"
        },
        plotBorderColor: '#1E1E1E'
      },
      title: {
        style: {
          color: '#CCCCCC',
          fontSize: '14px',
          fontWeight: '500'
        }
      },
      subtitle: {
        style: { color: '#888888' }
      },
      xAxis: {
        gridLineColor: '#1E1E1E',
        labels: { style: { color: '#888888' } },
        lineColor: '#2A2A2A',
        tickColor: '#2A2A2A',
        title: { style: { color: '#888888' } }
      },
      yAxis: {
        gridLineColor: '#1E1E1E',
        labels: { style: { color: '#888888' } },
        lineColor: '#2A2A2A',
        tickColor: '#2A2A2A',
        title: { style: { color: '#888888' } }
      },
      tooltip: {
        backgroundColor: '#1A1A1A',
        borderColor: '#2A2A2A',
        borderRadius: 8,
        style: { color: '#CCCCCC' }
      },
      plotOptions: {
        series: {
          dataLabels: {
            style: { color: '#CCCCCC', textOutline: 'none' }
          }
        }
      },
      legend: {
        backgroundColor: 'transparent',
        itemStyle: { color: '#888888' },
        itemHoverStyle: { color: '#EEEEEE' },
        itemHiddenStyle: { color: '#444444' }
      },
      credits: { style: { color: '#444444' } },
      drilldown: {
        activeAxisLabelStyle: { color: '#888888' },
        activeDataLabelStyle: { color: '#CCCCCC' }
      },
      navigation: {
        buttonOptions: {
          symbolStroke: '#888888',
          theme: { fill: '#1A1A1A' }
        }
      }
    });
  }

  // ── CHART OPTIONS ──

  chartOptions: Highcharts.Options = {
    chart: { type: 'column' },
    title: { text: 'Top 10 Productos Más Vendidos' },
    xAxis: { categories: [] },
    yAxis: { min: 0, title: { text: 'Cantidad Vendida' } },
    exporting: {
      enabled: true,
      buttons: {
        contextButton: {
          menuItems: ['viewFullscreen', 'separator', 'downloadPNG']
        }
      }
    },
    series: [{
      name: 'Cantidad',
      type: 'column',
      color: '#00D4FF',
      data: []
    }]
  };
  updateFlag: boolean = false;

  chartOptions2: Highcharts.Options = {
    chart: { type: 'bar' },
    title: { text: 'Top 10 Categorías Más Vendidas' },
    xAxis: { categories: [] },
    yAxis: { min: 0, title: { text: 'Cantidad Vendida' } },
    exporting: {
      enabled: true,
      buttons: { contextButton: { menuItems: ['viewFullscreen', 'separator', 'downloadPNG', 'downloadSVG'] } }
    },
    series: [{
      name: 'Cantidad',
      type: 'bar',
      color: '#3EBF7A',
      data: []
    }]
  };
  updateFlag2: boolean = false;

  chartOptions3: Highcharts.Options = {
    chart: { type: 'pie' },
    title: { text: 'Porcentaje de Ventas por Categoría' },
    tooltip: { pointFormat: '{series.name}: <b>{point.y}</b>' },
    accessibility: { point: { valueSuffix: '%' } },
    exporting: {
      enabled: true,
      buttons: { contextButton: { menuItems: ['viewFullscreen', 'separator', 'downloadPNG', 'downloadSVG'] } }
    },
    plotOptions: {
      pie: {
        allowPointSelect: true,
        cursor: 'pointer',
        borderColor: '#1A1A1A',
        dataLabels: {
          enabled: true,
          format: '<b>{point.name}</b>: {point.percentage:.1f} %',
          style: { color: '#CCCCCC', textOutline: 'none' }
        }
      }
    },
    series: [{
      name: 'Cantidad',
      type: 'pie',
      data: []
    }]
  };
  updateFlag3: boolean = false;

  constructor(
    private estadisticaService: EstadisticaService,
    private _loginService: LoginService,
  ) { }

  ngOnInit(): void {
    this.mes = 0;
    this.anio = 0;
    this.totalPedidos = 0;

    // Aplicar tema oscuro ANTES de cargar los gráficos
    this.aplicarTemaOscuro();

    // Activar fullscreen
    if ((Highcharts as any).Chart.prototype.fullscreen === undefined) {
      console.log('Fullscreen no disponible');
    }

    this.sesionIniciada = localStorage.getItem('token') !== null;
    if (this.sesionIniciada) {
      this.rolUsuario = this._loginService.getRolUsuario();
    }

    this.cargarInicio();
    this.cargarAniosDisponibles();
  }

  cargarInicio() {
    this.estadisticaService.listaTop10ProdCant().subscribe(response => {
      const datos = response.datos;
      const nombres = datos.map((item: any) => item.nomProducto);
      const cantidades = datos.map((item: any) => item.cantidad);

      this.chartOptions.xAxis = { ...this.chartOptions.xAxis, categories: nombres };
      (this.chartOptions.series as Highcharts.SeriesOptionsType[])[0] = {
        name: 'Cantidad', type: 'column', color: '#00D4FF', data: cantidades
      };
      this.updateFlag = true;
    });

    this.estadisticaService.listaTop10CatCant().subscribe(response => {
      const datos = response.datos;
      const nombres = datos.map((item: any) => item.nomCategoria);
      const cantidades = datos.map((item: any) => item.cantidad);

      this.chartOptions2.xAxis = { ...this.chartOptions2.xAxis, categories: nombres };
      (this.chartOptions2.series as Highcharts.SeriesOptionsType[])[0] = {
        name: 'Cantidad', type: 'bar', color: '#3EBF7A', data: cantidades
      };
      this.updateFlag2 = true;
    });

    this.estadisticaService.listaPctVentasCat().subscribe(response => {
      const datos = response.datos;
      const colores = ['#00D4FF', '#3EBF7A', '#F0B429', '#FF6B6B', '#BA68C8', '#64B5F6', '#81C784', '#FFD54F'];

      const pieData = datos.map((item: any, index: number) => ({
        name: item.nomCategoria,
        y: item.total,
        color: colores[index % colores.length]
      }));

      (this.chartOptions3.series as Highcharts.SeriesOptionsType[])[0] = {
        name: 'Cantidad', type: 'pie', data: pieData
      };
      this.updateFlag3 = true;
    });

    // ← LIMPIA ESTAS LLAMADAS DUPLICADAS:
    this.estadisticaService.obtenerTotalPedidos().subscribe(response => {
      this.totalVentas = response.total;  // ← Usa totalVentas
    });

    this.estadisticaService.obtenerTotalCosto().subscribe(response => {
      this.totalCosto = response.totalCosto;
    });

    this.estadisticaService.obtenerGanancia().subscribe(response => {
      this.ganancia = response.ganancia;
    });

    this.estadisticaService.listaTop10UsuarioCompradores(0, this.anio).subscribe(response => {
      this.listaTop10Usuarios = response.top10usuarios;
    });
  }

  cargarAniosDisponibles() {
    this.estadisticaService.listarAniosDisponibles().subscribe((resp: any) => {
      this.aniosDisponibles = resp.datos;
      if (this.aniosDisponibles.length > 0) {
        this.anio = this.aniosDisponibles[0];
        this.cargarMesesPorAnio();
      }
    });
  }

  cargarMesesPorAnio() {
    this.estadisticaService.listarMesesPorAnio(this.anio).subscribe((resp: any) => {
      this.mesesDisponibles = resp.datos;
      this.mes = 0;
      this.cargarEstadisticas();
    });
  }

  cargarEstadisticas() {
    if (this.mes === 0) {
      this.cargarInicio();
      return;
    }

    this.estadisticaService.listaTop10ProdCantMesAnio(this.mes, this.anio).subscribe(response => {
      const datos = response.datos;
      const nombres = datos.map((item: any) => item.nomProducto);
      const cantidades = datos.map((item: any) => item.cantidad);

      this.chartOptions.xAxis = { ...this.chartOptions.xAxis, categories: nombres };
      (this.chartOptions.series as Highcharts.SeriesOptionsType[])[0] = {
        name: 'Cantidad', type: 'column', color: '#00D4FF', data: cantidades
      };
      this.updateFlag = true;
    });

    this.estadisticaService.listaTop10CatCantMesAnio(this.mes, this.anio).subscribe(response => {
      const datos = response.datos;
      const nombres = datos.map((item: any) => item.nomCategoria);
      const cantidades = datos.map((item: any) => item.cantidad);

      this.chartOptions2.xAxis = { ...this.chartOptions2.xAxis, categories: nombres };
      (this.chartOptions2.series as Highcharts.SeriesOptionsType[])[0] = {
        name: 'Cantidad', type: 'bar', color: '#3EBF7A', data: cantidades
      };
      this.updateFlag2 = true;
    });

    this.estadisticaService.listaPctVentasCatMesAnio(this.mes, this.anio).subscribe(response => {
      const datos = response.datos;
      const colores = ['#00D4FF', '#3EBF7A', '#F0B429', '#FF6B6B', '#BA68C8', '#64B5F6', '#81C784', '#FFD54F'];

      const pieData = datos.map((item: any, index: number) => ({
        name: item.nomCategoria,
        y: item.total,
        color: colores[index % colores.length]
      }));

      (this.chartOptions3.series as Highcharts.SeriesOptionsType[])[0] = {
        name: 'Cantidad', type: 'pie', data: pieData
      };
      this.updateFlag3 = true;
    });

    // ← AGREGA ESTAS 3 LLAMADAS:
    this.estadisticaService.obtenerTotalPedidosPorMesAnio(this.mes, this.anio).subscribe(response => {
      this.totalVentas = response.total;  // ← Cambia totalPedidos por totalVentas
    });

    this.estadisticaService.obtenerTotalCostoPorMesAnio(this.mes, this.anio).subscribe(response => {
      this.totalCosto = response.totalCosto;
    });

    this.estadisticaService.obtenerGananciaPorMesAnio(this.mes, this.anio).subscribe(response => {
      this.ganancia = response.ganancia;
    });

    this.estadisticaService.listaTop10UsuarioCompradores(this.mes, this.anio).subscribe(response => {
      this.listaTop10Usuarios = response.top10usuarios;
    });
  }

  obtenerNombreMes(mes: number): string {
    const nombres = ['', 'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
                     'Julio', 'Agosto', 'Setiembre', 'Octubre', 'Noviembre', 'Diciembre'];
    return nombres[mes];
  }
}