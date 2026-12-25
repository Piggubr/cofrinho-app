/**
 * Enfeites de fim de ano (D-208): a data do aparelho diz o que vale, todo ano. Quem chama
 * aplica a chave de Perfil > Aparencia e o movimento reduzido.
 */
export interface Enfeites {
  /** Neve e gorro: 1/12 a 26/12. */
  neve: boolean;
  gorro: boolean;
  /** Chapeu de festa: 27/12 a 6/1. */
  chapeu: boolean;
  /** Confete na primeira abertura entre 1/1 e 6/1. */
  confete: boolean;
  /** Cartao "Meta para AAAA": 27/12 a 31/1, com o ano que comeca. */
  anoDaMeta: number | null;
}

export const CHAVE_DOS_ENFEITES = 'piggu_enfeites';
export const CHAVE_DO_CONFETE = 'piggu_confete_ano';
export const CHAVE_DA_META_FECHADA = 'piggu_meta_ano_fechado';

export function enfeitesDe(hoje: Date): Enfeites {
  const mes = hoje.getMonth() + 1;
  const dia = hoje.getDate();
  const natal = mes === 12 && dia <= 26;
  const fimDeDezembro = mes === 12 && dia >= 27;
  const comecoDeJaneiro = mes === 1 && dia <= 6;
  return {
    neve: natal,
    gorro: natal,
    chapeu: fimDeDezembro || comecoDeJaneiro,
    confete: comecoDeJaneiro,
    anoDaMeta: fimDeDezembro ? hoje.getFullYear() + 1 : mes === 1 ? hoje.getFullYear() : null,
  };
}
