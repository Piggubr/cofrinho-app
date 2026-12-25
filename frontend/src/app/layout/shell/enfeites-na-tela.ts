import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { EnfeitesDeHoje } from '../../core/ui/enfeites-de-hoje';

interface Pedaco {
  esquerda: number;
  atraso: number;
  duracao: number;
  tamanho: number;
  cor: string;
}

const CORES_DO_CONFETE = ['#ff4f9a', '#ffd23f', '#3fc1ff', '#7ee081', '#b388ff'];

function pedacos(quantos: number, cores: string[]): Pedaco[] {
  return Array.from({ length: quantos }, (_, i) => ({
    esquerda: Math.random() * 100,
    atraso: Math.random() * (cores.length > 1 ? 0.8 : 10),
    duracao: cores.length > 1 ? 2.2 + Math.random() * 1.2 : 8 + Math.random() * 8,
    tamanho: cores.length > 1 ? 6 + Math.random() * 6 : 3 + Math.random() * 5,
    cor: cores[i % cores.length],
  }));
}

/**
 * Neve no Natal e confete no primeiro dia do ano que o app abre (D-208). Por cima da tela,
 * sem receber toque e escondido do leitor de tela.
 */
@Component({
  selector: 'app-enfeites-na-tela',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { 'aria-hidden': 'true' },
  template: `
    @if (enfeites.neve()) {
      @for (p of neve; track $index) {
        <i
          class="floco"
          [style.left.%]="p.esquerda"
          [style.width.px]="p.tamanho"
          [style.height.px]="p.tamanho"
          [style.animation-delay.s]="-p.atraso"
          [style.animation-duration.s]="p.duracao"
        ></i>
      }
    }
    @if (confete()) {
      @for (p of confetes; track $index) {
        <i
          class="confete"
          [style.left.%]="p.esquerda"
          [style.width.px]="p.tamanho"
          [style.height.px]="p.tamanho * 0.45"
          [style.background]="p.cor"
          [style.animation-delay.s]="p.atraso"
          [style.animation-duration.s]="p.duracao"
        ></i>
      }
    }
  `,
  styles: `
    :host {
      position: fixed;
      inset: 0;
      z-index: 60;
      pointer-events: none;
      overflow: hidden;
    }
    i {
      position: absolute;
      top: -16px;
      display: block;
    }
    .floco {
      border-radius: 50%;
      background: #ffffff;
      /* No fundo claro o floco branco some: um contorno na cor do tema o desenha. */
      box-shadow:
        0 0 0 1px color-mix(in srgb, var(--destaque-1) 35%, transparent),
        0 0 4px color-mix(in srgb, var(--destaque-1) 30%, transparent);
      opacity: 0.9;
      animation: cair linear infinite;
    }
    .confete {
      border-radius: 2px;
      opacity: 0;
      animation: cair-girando ease-in 1 forwards;
    }
    @keyframes cair {
      to {
        transform: translate3d(24px, 105vh, 0);
      }
    }
    @keyframes cair-girando {
      0% {
        opacity: 1;
        transform: translate3d(0, 0, 0) rotate(0);
      }
      85% {
        opacity: 1;
      }
      100% {
        opacity: 0;
        transform: translate3d(-30px, 100vh, 0) rotate(720deg);
      }
    }
    @media (prefers-reduced-motion: reduce) {
      :host {
        display: none;
      }
    }
  `,
})
export class EnfeitesNaTela {
  protected readonly enfeites = inject(EnfeitesDeHoje);
  protected readonly neve = pedacos(30, ['#ffffff']);
  protected readonly confetes = pedacos(80, CORES_DO_CONFETE);
  protected readonly confete = signal(this.enfeites.usarConfete());

  constructor() {
    if (this.confete()) {
      setTimeout(() => this.confete.set(false), 4000);
    }
  }
}
