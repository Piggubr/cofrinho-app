import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { EnfeitesDeHoje } from '../../core/ui/enfeites-de-hoje';

/** Gorro de Papai Noel ou chapeu de festa no canto do porquinho do topo (D-208). */
@Component({
  selector: 'app-chapeu-da-marca',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { 'aria-hidden': 'true' },
  template: `
    @switch (enfeites.chapeu()) {
      @case ('gorro') {
        <svg viewBox="0 0 24 24" width="24" height="24">
          <path d="M4 17 C6 8 12 3 19 6 L16 9 C13 9 11 12 11 17 Z" fill="#e53935" />
          <rect x="3" y="15.5" width="11" height="4" rx="2" fill="#ffffff" />
          <circle cx="19.5" cy="6.5" r="2.4" fill="#ffffff" />
        </svg>
      }
      @case ('festa') {
        <svg viewBox="0 0 24 24" width="24" height="24">
          <path d="M5 20 L12 2 L19 20 Z" fill="#ffd23f" />
          <path d="M7.5 14 L16.5 14 L17.6 17 L6.4 17 Z" fill="#ff4f9a" />
          <path d="M9.6 8.5 L14.4 8.5 L15.2 10.8 L8.8 10.8 Z" fill="#3fc1ff" />
          <circle cx="12" cy="2.5" r="2" fill="#ff4f9a" />
        </svg>
      }
    }
  `,
  styles: `
    :host {
      position: absolute;
      top: -12px;
      right: -8px;
      transform: rotate(18deg);
      pointer-events: none;
      line-height: 0;
    }
  `,
})
export class ChapeuDaMarca {
  protected readonly enfeites = inject(EnfeitesDeHoje);
}
