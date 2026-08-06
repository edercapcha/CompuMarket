import { Component, OnInit } from '@angular/core';
import { InteligenciaService } from '../../services/inteligencia.service';
import * as Highcharts from 'highcharts';

@Component({
  selector: 'app-dashboard-inteligencia',
  //standalone: true,
  //imports: [],
  templateUrl: './dashboard-inteligencia.component.html',
  styleUrl: './dashboard-inteligencia.component.css'
})
export class DashboardInteligenciaComponent implements OnInit{

  productosSinVentas:any[] = [];
  productosBajoStock:any[] = [];
  productosBajaRotacion:any[] = [];
  alertas:any[] = [];

  analisisIA : string = "";
  analisisObj: any = null;
  cargandoIA = false;

  diagnosticoEstrategico: any = null;
  cargandoDiagnostico = false;

  /* highcharts */

  Highcharts: typeof Highcharts = Highcharts;

  chartTendenciaCategoria: Highcharts.Options = {
    chart: { type: 'line' },
    title: { text: 'Tendencia de ventas por categoría' },
    xAxis: { categories: [] },
    yAxis: { min: 0, title: { text: 'Monto vendido (S/.)' } },
    series: []
  };
  updateFlagTendenciaCategoria = false;

  chartConcentracionMarca: Highcharts.Options = {
    chart: { type: 'pie' },
    title: { text: 'Concentración de ventas por marca' },
    tooltip: { pointFormat: '{series.name}: <b>{point.y}%</b>' },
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
      name: 'Participación',
      type: 'pie',
      data: []
    }]
  };
  updateFlagConcentracionMarca = false;

  private aplicarTemaOscuro() {
    Highcharts.setOptions({
      chart: {
        backgroundColor: '#111111',
        style: { fontFamily: "'Inter', 'Roboto', sans-serif" },
        plotBorderColor: '#1E1E1E'
      },
      title: { style: { color: '#CCCCCC', fontSize: '14px', fontWeight: '500' } },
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
      legend: {
        backgroundColor: 'transparent',
        itemStyle: { color: '#888888' },
        itemHoverStyle: { color: '#EEEEEE' },
        itemHiddenStyle: { color: '#444444' }
      },
      credits: { style: { color: '#444444' } }
    });
  }

  constructor(private inteligenciaService: InteligenciaService) {}

  ngOnInit(): void {

    this.aplicarTemaOscuro(); //

    this.cargarSinVentas();
    this.cargarBajoStock();
    this.cargarBajaRotacion();
    this.cargarResumen();

  }

  cargarSinVentas(){
    this.inteligenciaService.productosSinVentas().subscribe(data =>{
      this.productosSinVentas = data.productos;
    });
  }

  cargarBajoStock(){
    this.inteligenciaService.productosBajoStock().subscribe(data =>{
      this.productosBajoStock = data.productos;
    });
  }

  cargarBajaRotacion(){
    this.inteligenciaService.productosBajaRotacion().subscribe(data =>{
      this.productosBajaRotacion = data.productos;
    });
  }

  cargarResumen(){
    this.inteligenciaService.resumenIA().subscribe(data =>{
      this.alertas = data.alertas;
    });
  }

  generarAnalisisIA(){

    this.cargandoIA = true;

    this.inteligenciaService.obtenerAnalisisIA()
    .subscribe(resp => {

        this.analisisIA = resp.analisisIA;

        this.cargandoIA = false;

    }, error => {

        this.cargandoIA = false;
        console.error(error);

    });

  }

  generarAnalisisOpenAI() {
  this.cargandoIA = true;

    this.inteligenciaService.obtenerAnalisisOpenAI()
      .subscribe(resp => {
        this.analisisIA = resp.analisisIA;
        try {
          this.analisisObj = JSON.parse(resp.analisisIA);
        } catch (e) {
          // Si no viene como JSON muestra el texto plano
          this.analisisObj = null;
        }
        this.cargandoIA = false;
      }, error => {
        this.cargandoIA = false;
        console.error(error);
      });
  }

  generarDiagnosticoEstrategico() {

    this.cargandoDiagnostico = true;

    this.inteligenciaService.obtenerAnalisisOpenAI2()
      .subscribe(resp => {

        let analisisTexto = resp.analisisIA;
        analisisTexto = analisisTexto.replace(/```json|```/g, '').trim();

        let analisisParseado: any = null;
        try {
          analisisParseado = JSON.parse(analisisTexto);
        } catch (e) {
          analisisParseado = null;
        }

        this.diagnosticoEstrategico = {
          analisis: analisisParseado,
          tendenciaCategoria: resp.tendenciaCategoria,
          tendenciaMarca: resp.tendenciaMarca,
          concentracionMarca: resp.concentracionMarca
        };

        this.armarGraficosDiagnostico(resp.tendenciaCategoria, resp.concentracionMarca);

        this.cargandoDiagnostico = false;

      }, error => {
        this.cargandoDiagnostico = false;
        console.error(error);
      });
  }

  private armarGraficosDiagnostico(tendenciaCategoria: any[], concentracionMarca: any[]) {

    // ── Gráfico de líneas: tendencia por categoría ──
    const categoriasUnicas = [...new Set(tendenciaCategoria.map((t: any) => t[1]))];
    const mesesUnicos = [...new Set(tendenciaCategoria.map((t: any) => t[2]))].sort();

    const series = categoriasUnicas.map(cat => ({
      name: cat,
      type: 'line' as const,
      data: mesesUnicos.map(mes => {
        const fila = tendenciaCategoria.find((t: any) => t[1] === cat && t[2] === mes);
        return fila ? fila[4] : 0;
      })
    }));

    

    this.chartTendenciaCategoria = {
      ...this.chartTendenciaCategoria,
      xAxis: { categories: mesesUnicos },
      series: series
    };
    this.updateFlagTendenciaCategoria = true;

    // ── Gráfico de torta: concentración por marca ──
    const dataConcentracion = concentracionMarca.map((c: any) => ({
      name: c[0],
      y: c[2]
    }));

    this.chartConcentracionMarca = {
      ...this.chartConcentracionMarca,
      series: [{
        name: 'Participación',
        type: 'pie',
        data: dataConcentracion
      }]
    };
    this.updateFlagConcentracionMarca = true;
  }

}
