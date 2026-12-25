import { DestroyRef, Injectable, computed, inject, signal } from '@angular/core';
import { CHAVE_DA_META_FECHADA, CHAVE_DO_CONFETE, enfeitesDe } from './enfeites';
import { Temas } from './tema';

function ler(chave: string): string | null {
  try {
    return localStorage.getItem(chave);
  } catch {
    return null;
  }
}

function gravar(chave: string, valor: string): void {
  try {
    localStorage.setItem(chave, valor);
  } catch {
    // Sem armazenamento (aba privada): vale ate fechar a aba.
  }
}

/**
 * O que aparece hoje (D-208): a data (relida quando a aba volta a ficar visivel, porque o app
 * aberto no dia 31 continua aberto no dia 1), a chave de Perfil > Aparencia e, para a neve e o
 * confete, o movimento reduzido do aparelho.
 */
@Injectable({ providedIn: 'root' })
export class EnfeitesDeHoje {
  private readonly ligados = inject(Temas).enfeites;
  private readonly hoje = signal(new Date());
  private readonly doDia = computed(() => enfeitesDe(this.hoje()));
  private readonly semMovimento =
    typeof matchMedia === 'function' && matchMedia('(prefers-reduced-motion: reduce)').matches;
  private readonly metaFechada = signal(ler(CHAVE_DA_META_FECHADA));

  readonly neve = computed(() => this.ligados() && this.doDia().neve && !this.semMovimento);
  readonly chapeu = computed<'gorro' | 'festa' | null>(() =>
    !this.ligados() ? null : this.doDia().gorro ? 'gorro' : this.doDia().chapeu ? 'festa' : null,
  );
  /** Os ~4 segundos de confete na tela. */
  readonly confete = signal(false);

  constructor() {
    const aoVoltar = () => {
      if (document.visibilityState === 'visible') {
        this.hoje.set(new Date());
        this.tentarConfete();
      }
    };
    document.addEventListener('visibilitychange', aoVoltar);
    inject(DestroyRef).onDestroy(() => document.removeEventListener('visibilitychange', aoVoltar));
  }

  /** Solta o confete se for a primeira vez do ano; a camada da tela chama ao abrir. */
  tentarConfete(): void {
    if (this.usarConfete()) {
      this.confete.set(true);
      setTimeout(() => this.confete.set(false), 4000);
    }
  }

  readonly anoDaMeta = computed(() => {
    const ano = this.doDia().anoDaMeta;
    return this.ligados() && ano !== null && this.metaFechada() !== String(ano) ? ano : null;
  });

  /** Verdadeiro so na primeira vez do ano em que o confete pode sair; marca o ano. */
  usarConfete(): boolean {
    this.hoje.set(new Date());
    const ano = String(this.hoje().getFullYear());
    if (!this.ligados() || !this.doDia().confete || this.semMovimento || ler(CHAVE_DO_CONFETE) === ano) {
      return false;
    }
    gravar(CHAVE_DO_CONFETE, ano);
    return true;
  }

  fecharMeta(): void {
    const ano = this.doDia().anoDaMeta;
    if (ano !== null) {
      gravar(CHAVE_DA_META_FECHADA, String(ano));
      this.metaFechada.set(String(ano));
    }
  }
}
