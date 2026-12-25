import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { EnfeitesDeHoje } from '../../core/ui/enfeites-de-hoje';
import { Icone } from '../../core/ui/icone';

/**
 * Cartao "Meta para AAAA" do Ano Novo (D-208). Leva ao formulario de objetivo do Painel;
 * quem ja usou o objetivo do gratuito cai no convite do Premium, que fica no mesmo lugar.
 */
@Component({
  selector: 'app-meta-do-ano',
  imports: [Icone],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (enfeites.anoDaMeta(); as ano) {
      <section class="cartao meta-do-ano" aria-labelledby="titulo-meta-do-ano">
        <div class="cartao-titulo">
          <h2 i18n id="titulo-meta-do-ano">Meta para {{ ano }}</h2>
          <button
            type="button"
            class="botao icone-so fantasma"
            i18n-aria-label
            aria-label="Fechar"
            (click)="enfeites.fecharMeta()"
          >
            <app-icone nome="fechar" [tamanho]="18" />
          </button>
        </div>
        <p i18n class="linha-detalhe">
          Ano novo, cofrinho novo. Que tal um objetivo para guardar dinheiro este ano?
        </p>
        <button i18n type="button" class="botao contorno pequeno" (click)="criar()">
          Criar objetivo
        </button>
      </section>
    }
  `,
  styles: `
    .meta-do-ano {
      margin-bottom: 0.9rem;
    }
    .linha-detalhe {
      margin-bottom: 0.75rem;
    }
  `,
})
export class MetaDoAno {
  protected readonly enfeites = inject(EnfeitesDeHoje);

  protected criar(): void {
    const campo = document.getElementById('nome-do-objetivo');
    const destino = campo ?? document.getElementById('titulo-objetivos');
    destino?.scrollIntoView?.({ behavior: 'smooth', block: 'center' });
    campo?.focus({ preventScroll: true });
  }
}
