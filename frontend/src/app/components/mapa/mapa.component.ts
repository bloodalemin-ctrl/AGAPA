import { Component, Input, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-mapa',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './mapa.component.html',
  styleUrls: ['./mapa.component.css']
})
export class MapaComponent implements OnChanges {
  @Input() docenteSeleccionado: any = null;

  nivelActivo: 'PB' | 'P1' | 'P2' = 'PB';
  salonModal: string | null = null;
  cubiculoModal: string | null = null;

  // Salones organizados por nivel y divididos por el pasillo/escalera central (≡)
  ed2Data: Record<'PB' | 'P1' | 'P2', { izq: string[], der: string[] }> = {
    PB: { izq: ['2001', '2002', '2003', '2004'], der: ['2005', '2006', '2007'] },
    P1: { izq: ['2101', '2102', '2103', '2104'], der: ['2105', '2106', '2107'] },
    P2: { izq: ['2201', '2202', '2203', '2204'], der: ['2205', '2206', '2207'] }
  };

  ed4Data: Record<'PB' | 'P1' | 'P2', { izq: string[], der: string[], dobleDer?: boolean }> = {
    PB: { izq: ['4001', '4002', '4003'], der: ['4004', '4005'], dobleDer: true },
    P1: { izq: ['4101', '4102', '4103'], der: ['4104', '4105', '4106'] },
    P2: { izq: ['4201', '4202', '4203'], der: ['4204', '4205', '4206'] }
  };

  ed1Data: Record<'PB' | 'P1' | 'P2', { izq: string[], der: string[] }> = {
    PB: { izq: ['1001', '1002', '1003', '1004'], der: ['1005', '1006', '1007'] },
    P1: { izq: ['1101', '1102', '1103', '1104'], der: ['1105', '1106', '1107'] },
    P2: { izq: ['1201', '1202', '1203', '1204'], der: ['1205', '1206', '1207'] }
  };

  ed3Data: Record<'PB' | 'P1' | 'P2', { izq: string[], der: string[] }> = {
    PB: { izq: ['1008', '1009', '1010', '1011'], der: ['1012', '1013', '1014'] },
    P1: { izq: ['1108', '1109', '1110', '1111'], der: ['1112', '1113', '1114'] },
    P2: { izq: ['1208', '1209', '1210', '1211'], der: ['1212', '1213', '1214'] }
  };

  // Edificio 5 por nivel
  ed5Norte: Record<'PB' | 'P1' | 'P2', string[]> = {
    PB: ['4008', '4009', '4010', '4011', '4012', '4013'],
    P1: ['4108', '4109', '4110', '4111', '4112', '4113'],
    P2: ['4208', '4209', '4210', '4211', '4212', '4213']
  };

  ed5Sur: Record<'PB' | 'P1' | 'P2', string[]> = {
    PB: ['3008', '3009', '3010', '3011', '3012', '3013'],
    P1: ['3108', '3109', '3110', '3111', '3112', '3113'],
    P2: ['3208', '3209', '3210', '3211', '3212', '3213']
  };

  ngOnChanges(): void {
    if (this.docenteSeleccionado?.salon) {
      const sal = this.docenteSeleccionado.salon.toString();
      if (sal.startsWith('20') || sal.startsWith('10') || sal.startsWith('30') || sal.startsWith('40')) {
        this.nivelActivo = 'PB';
      } else if (sal.startsWith('21') || sal.startsWith('11') || sal.startsWith('31') || sal.startsWith('41')) {
        this.nivelActivo = 'P1';
      } else if (sal.startsWith('22') || sal.startsWith('12') || sal.startsWith('32') || sal.startsWith('42')) {
        this.nivelActivo = 'P2';
      }
      this.abrirModal(this.docenteSeleccionado.salon, this.docenteSeleccionado.cubiculo);
    }
  }

  setNivel(lvl: 'PB' | 'P1' | 'P2') {
    this.nivelActivo = lvl;
  }

  esSalonDestacado(salon: string): boolean {
    return this.docenteSeleccionado?.salon === salon;
  }

  abrirModal(salon: string, cubiculo?: string) {
    if (salon === '///' || salon === 'WC') return;
    this.salonModal = salon;
    this.cubiculoModal = cubiculo || this.docenteSeleccionado?.cubiculo || 'C-101';
  }

  cerrarModal() {
    this.salonModal = null;
    this.cubiculoModal = null;
  }
}