import { Injectable, computed, inject, signal } from '@angular/core';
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
 * O que aparece hoje (D-208): a data de quando o app abriu, a chave de Perfil > Aparencia e,
 * para a neve e o confete, o movimento reduzido do aparelho.
 */
@Injectable({ providedIn: 'root' })
export class EnfeitesDeHoje {
  private readonly ligados = inject(Temas).enfeites;
  private readonly hoje = new Date();
  private readonly doDia = enfeitesDe(this.hoje);
  private readonly semMovimento =
    typeof matchMedia === 'function' && matchMedia('(prefers-reduced-motion: reduce)').matches;
  private readonly metaFechada = signal(ler(CHAVE_DA_META_FECHADA));

  readonly neve = computed(() => this.ligados() && this.doDia.neve && !this.semMovimento);
  readonly chapeu = computed<'gorro' | 'festa' | null>(() =>
    !this.ligados() ? null : this.doDia.gorro ? 'gorro' : this.doDia.chapeu ? 'festa' : null,
  );
  readonly anoDaMeta = computed(() => {
    const ano = this.doDia.anoDaMeta;
    return this.ligados() && ano !== null && this.metaFechada() !== String(ano) ? ano : null;
  });

  /** Verdadeiro so na primeira vez do ano em que o confete pode sair; marca o ano. */
  usarConfete(): boolean {
    const ano = String(this.hoje.getFullYear());
    if (!this.ligados() || !this.doDia.confete || this.semMovimento || ler(CHAVE_DO_CONFETE) === ano) {
      return false;
    }
    gravar(CHAVE_DO_CONFETE, ano);
    return true;
  }

  fecharMeta(): void {
    const ano = this.doDia.anoDaMeta;
    if (ano !== null) {
      gravar(CHAVE_DA_META_FECHADA, String(ano));
      this.metaFechada.set(String(ano));
    }
  }
}
